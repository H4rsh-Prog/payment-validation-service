package com.h4rsh_prog.payment_validation_service.v1.service.impl.validator.cache;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.springframework.stereotype.Service;

import com.h4rsh_prog.payment_validation_service.v1.repository.ValidationRulesRepository;
import com.h4rsh_prog.payment_validation_service.v1.repository.entity.ValidationRuleParamEntity;
import com.h4rsh_prog.payment_validation_service.v1.repository.entity.ValidationRulesEntity;

@Service 
public final class ValidatorCache {
    public static List<String> validatorNames;
    public static Map<String, Map<String, String>> validatorParams;
    
    private final ValidationRulesRepository validationRulesRepository;

    ValidatorCache(ValidationRulesRepository validationRulesRepository){
        this.validationRulesRepository = validationRulesRepository;
        init();
    }
    public void init(){
        validatorNames = new ArrayList<String>();
        validatorParams = new HashMap<String, Map<String, String>>();
        List<ValidationRulesEntity> entities = validationRulesRepository.findValidationRulesWithParamsByIsActiveTrueOrderByPriority();
        for(ValidationRulesEntity entity : entities) {
            validatorNames.add(entity.getValidatorName());
            Map<String, String> params = new HashMap<String, String>();
            entity.getParams().stream().forEach(new Consumer<ValidationRuleParamEntity>() {
                @Override
                public void accept(ValidationRuleParamEntity vrp) {
                    params.put(vrp.getParamName(), vrp.getParamValue());
                }
            });
            if(params.size()!=0) {
                validatorParams.put(entity.getValidatorName(), params);
            }
        }
    }
}
