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
import com.h4rsh_prog.payment_validation_service.constant.ErrorEnum;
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
        try {
            ValidationUtil.validate(payload);
        } catch (Exception e) {
            throw ErrorEnum.HMAC_MISSING_PAYLOAD.getError();
        }
        try {
            Mac mac = Mac.getInstance(Constant.HMAC_SHA256_ALGO);
            mac.init(new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), Constant.HMAC_SHA256_ALGO));
            return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException | InvalidKeyException exception) {
            throw ErrorEnum.HMAC_GENERATION_FAILURE.getError();
        }
    }

    @Override
    public void verifySignature(String payload, String incomingSignature) {
        String expectedSignature = this.generateSignature(payload);
        boolean isValid = expectedSignature.equals(incomingSignature);

        if (!isValid) {
            throw ErrorEnum.HMAC_INVALID_SIGNATURE.getError();
        }
    }

}