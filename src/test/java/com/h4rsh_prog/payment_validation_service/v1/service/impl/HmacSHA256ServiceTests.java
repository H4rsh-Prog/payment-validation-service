package com.h4rsh_prog.payment_validation_service.v1.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class HmacSHA256ServiceTests {
    private final HmacSHA256ServiceImpl hmacSHA256Service = new HmacSHA256ServiceImpl();

    @Test
    void generatesExpectedHmacSha256Signature() {
        String signature = hmacSHA256Service.generateSignature(
                "The quick brown fox jumps over the lazy dog",
                "key");

        assertEquals(
                "f7bc83f430538424b13298e6aa6fb143ef4d59a14946175997479dbc2d1a3cd8",
                signature);
    }
}