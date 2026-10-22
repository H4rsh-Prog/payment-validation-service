package com.h4rsh_prog.payment_validation_service.v1.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Service;

import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.HmacSHA256Service;

@Service
public class HmacSHA256ServiceImpl implements HmacSHA256Service {
    private static final String HMAC_SHA256 = "HmacSHA256";

    @Override
    public String generateSignature(String payload, String secret) {
        Objects.requireNonNull(payload, "payload must not be null");
        Objects.requireNonNull(secret, "secret must not be null");

        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256));
            return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException | InvalidKeyException exception) {
            throw new IllegalStateException("Unable to generate HMAC-SHA256 signature", exception);
        }
    }
}