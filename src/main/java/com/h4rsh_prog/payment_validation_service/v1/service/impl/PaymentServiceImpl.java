package com.h4rsh_prog.payment_validation_service.v1.service.impl;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentRequest;
import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentResponse;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.PaymentService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j 
public class PaymentServiceImpl implements PaymentService {
    
    @Override
    public PaymentResponse createPayment(PaymentRequest request) {  //TODO : Implement CreatePayment Functionality
        log.info("Payment creation requested");
        String txnRef = UUID.randomUUID().toString();
        log.info("Payment transaction generated");
        return new PaymentResponse(txnRef, request);
    }
}