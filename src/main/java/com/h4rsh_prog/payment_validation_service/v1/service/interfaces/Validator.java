package com.h4rsh_prog.payment_validation_service.v1.service.interfaces;

import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentRequest;

public interface Validator {
    void validate(PaymentRequest request);
}
