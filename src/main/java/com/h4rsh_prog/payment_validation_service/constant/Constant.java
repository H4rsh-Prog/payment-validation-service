package com.h4rsh_prog.payment_validation_service.constant;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

@Slf4j 
public final class Constant {
	public static final String HMAC_SHA256_ALGO = "HmacSHA256";
	public static final String HMAC_HEADER = "Hmac-Signature";
    public static final String HMAC_PROPERTY = "${security.hmac.secret-key}";
    public static final String MERCHANT_SYSTEM_NAMESAKE = "MERCHANT";

    @PostConstruct
    public void init(){
        log.info("Constant Initalized : HMAC_SHA256_ALGO[{}]", HMAC_SHA256_ALGO);
        log.info("Constant Initalized : HMAC_HEADER[{}]", HMAC_HEADER);
        log.info("Constant Initalized : HMAC_PROPERTY[{}]", HMAC_PROPERTY);
        log.info("Constant Initalized : MERCHANT_SYSTEM_NAMESAKE[{}]", MERCHANT_SYSTEM_NAMESAKE);
    }
}
