package com.h4rsh_prog.payment_validation_service.v1.service.interfaces;

import org.springframework.http.ResponseEntity;

import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentRequest;
import com.h4rsh_prog.payment_validation_service.v1.dto.StripeProviderCheckoutSessionResponse;

public interface PaymentService {
    ResponseEntity<StripeProviderCheckoutSessionResponse> createPayment(PaymentRequest request);
}