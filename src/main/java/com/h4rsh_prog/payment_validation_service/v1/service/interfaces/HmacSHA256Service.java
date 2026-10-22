package com.h4rsh_prog.payment_validation_service.v1.service.interfaces;

public interface HmacSHA256Service {
    String generateSignature(String payload);
    void verifySignature(String payload, String incomingSignature);
}