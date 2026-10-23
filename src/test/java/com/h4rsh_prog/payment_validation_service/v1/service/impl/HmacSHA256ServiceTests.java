package com.h4rsh_prog.payment_validation_service.v1.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.HmacSHA256Service;

public class HmacSHA256ServiceTests {
    private final HmacSHA256Service hmacSHA256Service = new HmacSHA256ServiceImpl("key");

    @Test
    void generatesExpectedHmacSha256Signature() {
        String signature = hmacSHA256Service.generateSignature("The quick brown fox jumps over the lazy dog");

        assertEquals(
                "f7bc83f430538424b13298e6aa6fb143ef4d59a14946175997479dbc2d1a3cd8",
                signature);
    }
    @Test
    void verifiesIncomingHmacSha256Signature(){
        try {
            hmacSHA256Service.verifySignature("The quick brown fox jumps over the lazy dog", "f7bc83f430538424b13298e6aa6fb143ef4d59a14946175997479dbc2d1a3cd8");
        } catch (Exception e) {
            assertTrue(false);
        }
    }
}