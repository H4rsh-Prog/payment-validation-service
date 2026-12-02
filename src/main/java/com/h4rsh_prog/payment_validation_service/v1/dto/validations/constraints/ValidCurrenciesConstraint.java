package com.h4rsh_prog.payment_validation_service.v1.dto.validations.constraints;

import java.util.List;

import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentRequest;
import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentRequest.Payment.LineItem;
import com.h4rsh_prog.payment_validation_service.v1.dto.validations.ValidCurrencies;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidCurrenciesConstraint implements ConstraintValidator<ValidCurrencies, PaymentRequest.Payment> {

    @Override
    public boolean isValid(PaymentRequest.Payment payment, ConstraintValidatorContext context) {
        if (payment == null)
            return true;
        String expectedCurrency = payment.currency();
        if (expectedCurrency == null || expectedCurrency.isBlank())
            return true;
        List<LineItem> lineItems = payment.order();
        if(lineItems == null || lineItems.isEmpty()) {
            return true;
        }
        for (LineItem item : lineItems) {
            if (item == null) {
                return true;
            }
            String actualCurrency = item.currency();
            if(actualCurrency == null || actualCurrency.isBlank()) {
                return true;
            }
            if (!actualCurrency.equals(expectedCurrency)) {
                return false;
            }
        }
        return true;
    }

}
