package com.h4rsh_prog.payment_validation_service.v1.service.handler;

import java.util.List;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import com.h4rsh_prog.payment_validation_service.constant.ErrorEnum;
import com.h4rsh_prog.payment_validation_service.constant.ValidatorEnum;
import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentRequest;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.Validator;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.ValidatorCache;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
public class PaymentServiceValidationHandler {
    private final ApplicationContext applicationContext;
    private final ValidatorCache validatorCache;

    public void validateRules(PaymentRequest request){
        List<Class<? extends Validator>> validatorClasses = ValidatorEnum.getValidatorList(validatorCache.getValidatorNames());
        for(Class<? extends Validator> clazz : validatorClasses) {
            Validator validation = applicationContext.getBean(clazz);
            try {
                validation.validate(request);
            } catch (Exception e) {
                if(e instanceof com.h4rsh_prog.payment_validation_service.exception.dto.Error) {
                    throw e;
                } else {
                    throw ErrorEnum.PAYMENT_VALIDATION_FAILED.getError();
                }
            }
        }
    }
}
