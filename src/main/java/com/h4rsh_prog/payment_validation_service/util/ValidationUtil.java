package com.h4rsh_prog.payment_validation_service.util;

import java.util.Objects;


public class ValidationUtil {

    public static void validate(String value){
        if(Objects.requireNonNull(value, "Null-Check Failed").isBlank()) { 
            throw new RuntimeException("Blank-Check Failed");
        }
    }
    public static void validate(Object value){
        Objects.requireNonNull(value, "Null-Check Failed");
    }
}
