package com.h4rsh_prog.payment_validation_service.v1.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentRequest;
import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentResponse;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.PaymentService;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.json.JsonMapper;

@RestController
@RequestMapping("/v1/payments")
@Slf4j 
public class PaymentController { 
    private final PaymentService paymentService;
    private final JsonMapper jsonMapper;

    public PaymentController(
        PaymentService paymentService,
        JsonMapper jsonMapper
    ) {
        this.paymentService = paymentService;
        this.jsonMapper = jsonMapper;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment( //TODO : Implement CreatePayment Functionality
        @RequestBody PaymentRequest request
    ) {
        log.info("Starting payment creation service call: req=\n{}",
            jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsString(request));
        
        PaymentResponse response = paymentService.createPayment(request);
        
        log.info("Payment creation service call completed: res=\n{}",
            jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsString(response));
        return ResponseEntity.accepted().body(response);
    }
}