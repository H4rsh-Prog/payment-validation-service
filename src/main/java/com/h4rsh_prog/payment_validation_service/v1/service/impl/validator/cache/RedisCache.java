package com.h4rsh_prog.payment_validation_service.v1.service.impl.validator.cache;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.h4rsh_prog.payment_validation_service.v1.repository.ValidationRulesRepository;
import com.h4rsh_prog.payment_validation_service.v1.repository.entity.ValidationRuleParamEntity;
import com.h4rsh_prog.payment_validation_service.v1.repository.entity.ValidationRulesEntity;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.ValidatorCache;

@Service 
@ConditionalOnProperty (
    prefix = "validator.cache",
    name = "type",
    havingValue = "redis"
)
public final class RedisCache implements ValidatorCache {
    private static final String LIST_NAME = "validator-rules";
    private static final String MAP_PREFIX = "validator-param-";

    private static ListOperations<String, String> listOperations;
    private static HashOperations<String, String, String> hashOperations;

    private final ValidationRulesRepository validationRulesRepository;
    private final RedisTemplate<String, String> redisTemplate;

    RedisCache(
        ValidationRulesRepository validationRulesRepository,
        RedisTemplate<String, String> redisTemplate
    ){
        this.validationRulesRepository = validationRulesRepository;
        this.redisTemplate = redisTemplate;
        listOperations = redisTemplate.opsForList();
        hashOperations = redisTemplate.opsForHash();
        setUp();
    }
    public void setUp(){
        flushCache();
        List<String> validatorNames = new ArrayList<>();
        List<ValidationRulesEntity> entities = validationRulesRepository.findValidationRulesWithParamsByIsActiveTrueOrderByPriority();
        for(ValidationRulesEntity entity : entities) {
            validatorNames.add(entity.getValidatorName());
            entity.getParams().stream().forEach(new Consumer<ValidationRuleParamEntity>() {
                @Override
                public void accept(ValidationRuleParamEntity vrp) {
                    hashOperations.put(
                        MAP_PREFIX+entity.getValidatorName(),
                        vrp.getParamName(),
                        vrp.getParamValue()
                    );
                }
            });
        }
        listOperations.rightPushAll(LIST_NAME, validatorNames);
    }
    private void flushCache(){
        List<String> previousNames = listOperations.range(LIST_NAME, 0, -1);
        redisTemplate.delete(LIST_NAME);
        if (previousNames != null && !previousNames.isEmpty()) {
            List<String> oldParamKeys = new ArrayList<>();
            for (String name : previousNames) {
                oldParamKeys.add(MAP_PREFIX + name);
            }
            redisTemplate.delete(oldParamKeys);
        }
    }
    
    @Override 
    public List<String> getValidatorNames() {
        return listOperations.range(LIST_NAME, 0, -1);
    }
    @Override 
    public String getParam(String validatorName, String paramName) {
        String param = hashOperations.get(MAP_PREFIX + validatorName, paramName);

        if(param == null || param.isBlank()) {
            setUp();
            param = hashOperations.get(MAP_PREFIX + validatorName, paramName);    
            if(param == null || param.isBlank()) {
                throw com.h4rsh_prog.payment_validation_service.constant.ErrorEnum
                    .INVALID_VALIDATION_RULE_PARAM.getError();
            }
        }

        return param;
    }
}
