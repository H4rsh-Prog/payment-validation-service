package com.h4rsh_prog.payment_validation_service.v1.dto;

import java.math.BigDecimal;

public record PaymentResponse(String paymentId, BigDecimal amount, String currency) {
	@Override
	public String toString() {
		return "PaymentResponse[paymentId=" + paymentId + ", amount=" + amount
				+ ", currency=" + currency + "]";
	}
}