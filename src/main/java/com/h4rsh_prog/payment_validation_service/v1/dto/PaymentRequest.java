package com.h4rsh_prog.payment_validation_service.v1.dto;

import java.util.List;

public record PaymentRequest(EndUser user, Payment payment) {
	public record Payment(
			String merchantTxnRef,
			String paymentType,
			String paymentMethod,
			String paymentProvider,
			String cancelUrl,
			String successUrl,
			Long totalAmount,
			String currency,
			List<LineItem> order) {
		public record LineItem(
				String name,
				Integer quantity,
				String currency,
				Long amount
		) {}
	}

	public record EndUser(
			String endUserId,
			String firstName,
			String lastName,
			String email,
			Long phone,
			String country,
			String locale
	) {}
}