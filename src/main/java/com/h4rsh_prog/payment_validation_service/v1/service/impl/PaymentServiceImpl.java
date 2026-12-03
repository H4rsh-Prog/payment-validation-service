package com.h4rsh_prog.payment_validation_service.v1.service.impl;

import java.util.Objects;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.h4rsh_prog.payment_validation_service.constant.ErrorEnum;
import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentRequest;
import com.h4rsh_prog.payment_validation_service.v1.dto.StripeProviderCheckoutSessionResponse;
import com.h4rsh_prog.payment_validation_service.v1.service.handler.PaymentServiceValidationHandler;
import com.h4rsh_prog.payment_validation_service.v1.service.handler.StripeProviderClient;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.PaymentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j 
@RequiredArgsConstructor 
public class PaymentServiceImpl implements PaymentService {

    private final PaymentServiceValidationHandler paymentServiceValidationHandler;
    private final StripeProviderClient stripeProviderClient;

    @Override
    public ResponseEntity<StripeProviderCheckoutSessionResponse> createPayment(PaymentRequest request) {  //TODO : Implement CreatePayment Functionality        
        try {
            Objects.requireNonNull(request);
        } catch (NullPointerException e) {
            throw ErrorEnum.PV_INVALID_REQUEST_BODY.getError();
        }
        paymentServiceValidationHandler.validateRules(request);
        
        return stripeProviderClient.makeCheckoutSessionHttpCall(request);
    }
}