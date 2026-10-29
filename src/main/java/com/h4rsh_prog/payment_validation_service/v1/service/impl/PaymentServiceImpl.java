package com.h4rsh_prog.payment_validation_service.v1.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import com.h4rsh_prog.payment_validation_service.constant.ValidatorEnum;
import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentRequest;
import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentResponse;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.PaymentService;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.Validator;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j 
public class PaymentServiceImpl implements PaymentService {

    private final ApplicationContext applicationContext;
    private final Environment environment;

    public PaymentServiceImpl(ApplicationContext applicationContext, Environment environment) {
        this.applicationContext = applicationContext;
        this.environment = environment;
    }

    @Override
    public PaymentResponse createPayment(PaymentRequest request) {  //TODO : Implement CreatePayment Functionality        
        validateRules(request);

        String txnRef = UUID.randomUUID().toString();
        return new PaymentResponse(txnRef, request);
    }

    public void validateRules(PaymentRequest request){
        String ruleList = environment.getProperty("validator.rule-check-list", "");
        String[] rules = ruleList.split(",");
        List<Class<? extends Validator>> validatorClasses = ValidatorEnum.getValidatorList(rules);
        for(Class<? extends Validator> clazz : validatorClasses) {
            Validator validation = applicationContext.getBean(clazz);
            validation.validate(request);
        }
    }
}