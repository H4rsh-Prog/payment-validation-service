package com.h4rsh_prog.payment_validation_service.v1.dto;

public record PaymentResponse(String txnRef, PaymentRequest request) {}