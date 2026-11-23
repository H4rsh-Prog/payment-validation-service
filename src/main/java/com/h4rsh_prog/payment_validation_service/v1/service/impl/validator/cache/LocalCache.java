package com.h4rsh_prog.payment_validation_service.v1.service.impl.validator.cache;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import com.h4rsh_prog.payment_validation_service.v1.repository.ValidationRulesRepository;
import com.h4rsh_prog.payment_validation_service.v1.repository.entity.ValidationRuleParamEntity;
import com.h4rsh_prog.payment_validation_service.v1.repository.entity.ValidationRulesEntity;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.ValidatorCache;

@Service 
@ConditionalOnProperty (
    prefix = "validator.cache",
    name = "type",
    havingValue = "local",
    matchIfMissing = true
)
public final class LocalCache implements ValidatorCache {
    private static final String MAP_PREFIX = "validator-param-";
    private static List<String> validationRules;
    private static Map<String, Map<String, String>> validationParams;

    private final ValidationRulesRepository validationRulesRepository;

    LocalCache(ValidationRulesRepository validationRulesRepository){
        this.validationRulesRepository = validationRulesRepository;
        validationRules = new ArrayList<String>();
        validationParams = new HashMap<String, Map<String, String>>();
        setUp();
    }
    public void setUp(){
        flushCache();
        List<ValidationRulesEntity> entities = validationRulesRepository.findValidationRulesWithParamsByIsActiveTrueOrderByPriority();
        for(ValidationRulesEntity entity : entities) {
            validationRules.add(entity.getValidatorName());
            Map<String, String> params = new HashMap<String, String>();
            entity.getParams().stream().forEach(new Consumer<ValidationRuleParamEntity>() {
                @Override
                public void accept(ValidationRuleParamEntity vrp) {
                    params.put(
                        vrp.getParamName(),
                        vrp.getParamValue()
                    );
                }
            });
            validationParams.put(MAP_PREFIX+entity.getValidatorName(), params);
        }
    }
    private void flushCache(){
        validationRules.clear();
        for(java.util.Map.Entry<String, Map<String, String>> e : validationParams.entrySet()) {
            e.getValue().clear();
        }
        validationParams.clear();
    }
    
    @Override 
    public List<String> getValidatorNames() {
        return validationRules.subList(0, validationRules.size());
    }
    @Override 
    public String getParam(String validatorName, String paramName) {
        Map<String, String> params = validationParams.get(MAP_PREFIX + validatorName);
        String param = params == null ? null : params.get(paramName);

        if(param == null || param.isBlank()) {
            setUp();
            params = validationParams.get(MAP_PREFIX + validatorName);
            param = params == null ? null : params.get(paramName);
            if(param == null || param.isBlank()) {
                throw com.h4rsh_prog.payment_validation_service.constant.ErrorEnum
                    .INVALID_VALIDATION_RULE_PARAM.getError();
            }
        }

        return param;
    }
}
