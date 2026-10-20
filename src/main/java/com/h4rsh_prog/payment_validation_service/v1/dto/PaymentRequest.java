package com.h4rsh_prog.payment_validation_service.v1.dto;

import java.math.BigDecimal;

public record PaymentRequest(BigDecimal amount, String currency) {
	@Override
	public String toString() {
		return "PaymentRequest[amount=" + amount + ", currency=" + currency + "]";
	}
}