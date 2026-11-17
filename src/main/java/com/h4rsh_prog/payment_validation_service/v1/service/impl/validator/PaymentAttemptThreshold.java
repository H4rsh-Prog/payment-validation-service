package com.h4rsh_prog.payment_validation_service.v1.service.impl.validator;

import org.springframework.stereotype.Service;

import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentRequest;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.Validator;

@Service 
public class PaymentAttemptThreshold implements Validator {

    @Override
    public void validate(PaymentRequest request) {
        // TODO Auto-generated method stub
    }
    
}
