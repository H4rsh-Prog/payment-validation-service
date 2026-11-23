package com.h4rsh_prog.payment_validation_service.v1.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentRequest;
import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentResponse;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.PaymentService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/v1/payments")
@Slf4j 
public class PaymentController { 
    private final PaymentService paymentService;

    public PaymentController(
        PaymentService paymentService
    ) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(
        @Valid @RequestBody PaymentRequest request
    ) {
        PaymentResponse response = paymentService.createPayment(request); 
        return ResponseEntity.accepted().body(response);
    }
}