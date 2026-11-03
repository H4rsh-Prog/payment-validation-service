package com.h4rsh_prog.payment_validation_service.util;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.h4rsh_prog.payment_validation_service.constant.ErrorEnum;
import com.h4rsh_prog.payment_validation_service.exception.dto.Error;

class ValidationUtilTests {

    @Test
    void rejectsNullStringWithCustomError() {
        Error error = assertThrows(Error.class, () -> ValidationUtil.validate((String) null));

        assertSame(ErrorEnum.VALIDATION_VALUE_NULL.getError(), error);
    }

    @Test
    void rejectsBlankStringWithCustomError() {
        Error error = assertThrows(Error.class, () -> ValidationUtil.validate(" \t"));

        assertSame(ErrorEnum.VALIDATION_VALUE_BLANK.getError(), error);
    }

    @Test
    void rejectsNullObjectWithCustomError() {
        Error error = assertThrows(Error.class, () -> ValidationUtil.validate((Object) null));

        assertSame(ErrorEnum.VALIDATION_VALUE_NULL.getError(), error);
    }
}