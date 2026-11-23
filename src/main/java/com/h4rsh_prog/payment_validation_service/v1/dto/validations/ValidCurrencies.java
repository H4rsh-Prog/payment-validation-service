package com.h4rsh_prog.payment_validation_service.v1.dto.validations;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.h4rsh_prog.payment_validation_service.v1.dto.validations.constraints.ValidCurrenciesConstraint;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = {ValidCurrenciesConstraint.class})
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidCurrencies {
    String message() default "mismatch between global currency field and currencies of line-items";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
