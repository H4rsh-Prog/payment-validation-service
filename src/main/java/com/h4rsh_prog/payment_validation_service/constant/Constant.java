package com.h4rsh_prog.payment_validation_service.constant;

import lombok.extern.slf4j.Slf4j;

@Slf4j 
public final class Constant {
	public static final String HMAC_SHA256_ALGO = "HmacSHA256";
	public static final String HMAC_HEADER = "Hmac-Signature";
    public static final String HMAC_PROPERTY = "${security.hmac.secret-key}";
    public static final String MERCHANT_SYSTEM_NAMESAKE = "MERCHANT";
    
    public static final String REGEX_URL = "^https?://[A-Za-z0-9.-]+(?::[0-9]{1,5})?(?:[/?#][A-Za-z0-9._~:/?#\\\\[\\\\]@!$&'()*+,;=%-]*)?$";
    public static final String REGEX_CURRENCY = "^[A-Z]{3}$";
}
