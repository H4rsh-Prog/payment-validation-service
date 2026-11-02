package com.h4rsh_prog.payment_validation_service.util;

import java.util.Objects;


public class ValidationUtil {

    public static void validate(String value){
        if(Objects.requireNonNull(value, "NULL CHECK FAILED").isBlank()) {
            throw new IllegalArgumentException("BLANK CHECK FAILED");
        }
        if(value == null || value.isBlank()) {
        }
    }
    public static void validate(Object value){
        Objects.requireNonNull(value, "NULL CHECK FAILED");
    }
}
