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
    public PaymentResponse createPayment(PaymentRequest request) {
        log.info("Payment creation requested: req={}",
                request);
        String paymentId = UUID.randomUUID().toString();
        return new PaymentResponse(paymentId, request.amount(), request.currency());
    }
}