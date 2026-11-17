package com.h4rsh_prog.payment_validation_service.v1.service.impl;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import com.h4rsh_prog.payment_validation_service.constant.ErrorEnum;
import com.h4rsh_prog.payment_validation_service.constant.ValidatorEnum;
import com.h4rsh_prog.payment_validation_service.exception.dto.Error;
import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentRequest;
import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentResponse;
import com.h4rsh_prog.payment_validation_service.v1.repository.ValidationRulesRepository;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.PaymentService;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.Validator;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j 
public class PaymentServiceImpl implements PaymentService {

    private final ApplicationContext applicationContext;
    private final List<Class<? extends Validator>> validatorClasses;

    public PaymentServiceImpl(ApplicationContext applicationContext, Environment environment, ValidationRulesRepository validationRulesRepository) {
        this.applicationContext = applicationContext;
        List<String> ruleList = validationRulesRepository.findValidatorNameByIsActiveTrueOrderByPriorityAsc();
        log.info("INITIALIZED BUSINESS VALIDATION RULE LIST : {}",ruleList);
        this.validatorClasses = ValidatorEnum.getValidatorList(ruleList);
    }

    @Override
    public PaymentResponse createPayment(PaymentRequest request) {  //TODO : Implement CreatePayment Functionality        
        try {
            Objects.requireNonNull(request);
        } catch (NullPointerException e) {
            throw ErrorEnum.INVALID_REQUEST_BODY.getError();
        }
        validateRules(request);

        String txnRef = UUID.randomUUID().toString();
        return new PaymentResponse(txnRef, request);
    }

    public void validateRules(PaymentRequest request){
        for(Class<? extends Validator> clazz : validatorClasses) {
            Validator validation = applicationContext.getBean(clazz);
            try {
                validation.validate(request);
            } catch (Exception e) {
                if(e instanceof Error) {
                    throw e;
                } else {
                    throw ErrorEnum.PAYMENT_VALIDATION_FAILED.getError();
                }
            }
        }
    }
}