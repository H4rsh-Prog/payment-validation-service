package com.h4rsh_prog.payment_validation_service.util;

import com.h4rsh_prog.payment_validation_service.constant.ErrorEnum;

public class ValidationUtil {

    public static void validate(String value){
        if (value == null) {
            throw ErrorEnum.VALIDATION_VALUE_NULL.getError();
        }

        if (value.isBlank()) {
            throw ErrorEnum.VALIDATION_VALUE_BLANK.getError();
        }
    }

    public static void validate(Object value){
        if (value == null) {
            throw ErrorEnum.VALIDATION_VALUE_NULL.getError();
        }
    }
}
