package com.h4rsh_prog.payment_validation_service.constant;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.h4rsh_prog.payment_validation_service.v1.service.impl.validator.DuplicateTxnReference;
import com.h4rsh_prog.payment_validation_service.v1.service.impl.validator.PaymentAttemptThreshold;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.Validator;

import lombok.extern.slf4j.Slf4j;

@Slf4j 
public enum ValidatorEnum {
    DUPLICATE_TXN_REFERENCE("DUPLICATE_TXN_REFERENCE", DuplicateTxnReference.class),
    PAYMENT_ATTEMPT_THRESHOLD("PAYMENT_ATTEMPT_THRESHOLD", PaymentAttemptThreshold.class)

    ;
    private final String rule;
    private final Class<? extends Validator> validatorClass;

    private ValidatorEnum(String rule, Class<? extends Validator> validatorClass) {
        this.rule = rule;
        this.validatorClass = validatorClass;
    }

    public static List<Class<? extends Validator>> getValidatorList(List<String> rules) {
        List<String> invalidRules = new ArrayList<>();
        List<Class<? extends Validator>> validatorClasses = new ArrayList<>();

        for (String rule : rules) {
            ValidatorEnum matched = Arrays.stream(ValidatorEnum.values())
                .filter(validator -> validator.rule.equals(rule))
                .findFirst()
                .orElse(null);
            if (matched != null) {
                validatorClasses.add(matched.validatorClass);
            } else {
                invalidRules.add(rule);
            }
        }

        if (!invalidRules.isEmpty()) {
            log.error("Undefined validator rules: {}", invalidRules);
            throw ErrorEnum.VALIDATOR_CONFIGURATION_FAILURE.getError();
        }

        return validatorClasses;
    }
    public static Class<? extends Validator> getValidator(String rule) {
        for(ValidatorEnum validator : ValidatorEnum.values()) {
            if(validator.rule.equals(rule)) return validator.validatorClass;
        }
        
        log.error("Undefined validator rule: {}", rule);
        throw ErrorEnum.VALIDATOR_CONFIGURATION_FAILURE.getError();
    }
}