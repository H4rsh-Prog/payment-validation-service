package com.h4rsh_prog.payment_validation_service.v1.dto;

public record StripeProviderCheckoutSessionResponse(
    String providerRef,
    String paymentStatus,
    String hostedPageUrl
) {}
