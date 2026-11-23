package com.h4rsh_prog.payment_validation_service.v1.dto.validations;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import com.h4rsh_prog.payment_validation_service.v1.dto.validations.constraints.ValidTotalPaymentConstraint;

@Documented
@Constraint(validatedBy = {ValidTotalPaymentConstraint.class})
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidTotalPayment {
    String message() default "mismatch between totalAmount and sum total of line-items";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
