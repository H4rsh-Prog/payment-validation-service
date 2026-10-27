package com.h4rsh_prog.payment_validation_service.v1.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.h4rsh_prog.payment_validation_service.constant.Constant;
import com.h4rsh_prog.payment_validation_service.util.ValidationUtil;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.HmacSHA256Service;

@Service
public class HmacSHA256ServiceImpl implements HmacSHA256Service {
    private final String secretKey;

    public HmacSHA256ServiceImpl(@Value(Constant.HMAC_PROPERTY) String secretKey) {
        ValidationUtil.validate(secretKey);
        this.secretKey = secretKey;
    }

    @Override
    public String generateSignature(String payload) {
        ValidationUtil.validate(payload);

        try {
            Mac mac = Mac.getInstance(Constant.HMAC_SHA256_ALGO);
            mac.init(new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), Constant.HMAC_SHA256_ALGO));
            return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException | InvalidKeyException exception) {
            throw new IllegalStateException("Unable to generate HMAC-SHA256 signature", exception);
        }
    }

    @Override
    public void verifySignature(String payload, String incomingSignature) {
        String expectedSignature = this.generateSignature(payload);
        boolean isValid = expectedSignature.equals(incomingSignature);

        if (!isValid) {
            throw new RuntimeException(String.format(
                    "Invalid Signature, Incoming Signature from Invoker did not match Expecting Signature: \nincoming={}\nexpected={}",
                    incomingSignature,
                    expectedSignature));
        }
    }

}