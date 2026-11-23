package com.h4rsh_prog.payment_validation_service.v1.dto;

import java.util.List;

import com.h4rsh_prog.payment_validation_service.constant.Constant;
import com.h4rsh_prog.payment_validation_service.v1.dto.validations.ValidCurrencies;
import com.h4rsh_prog.payment_validation_service.v1.dto.validations.ValidTotalPayment;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PaymentRequest(
		@NotNull(message = "user is required") @Valid EndUser user,
		@ValidTotalPayment @ValidCurrencies @NotNull(message = "payment is required") @Valid Payment payment) {
	public record Payment(
			@NotBlank(message = "merchantTxnRef is required") @Size(max = 128, message = "merchantTxnRef must not exceed 128 characters")
			@Pattern(regexp = "^[A-Za-z0-9][A-Za-z0-9._:-]*$", message = "merchantTxnRef must start with a letter or digit and contain only letters, digits, '.', '_', ':' or '-'") 			String merchantTxnRef,
			@NotBlank(message = "paymentType is required") @Pattern(regexp = "^SALE$", message = "paymentType must be SALE") 																	String paymentType,
			@NotBlank(message = "paymentMethod is required") @Pattern(regexp = "^(CARD|APM)$", message = "paymentMethod must be CARD or APM") 													String paymentMethod,
			@NotBlank(message = "paymentProvider is required") @Pattern(regexp = "^STRIPE$", message = "paymentProvider must be STRIPE") 														String paymentProvider,
			@Pattern(regexp = Constant.REGEX_URL, message = "cancelUrl must be a valid HTTP or HTTPS URL") 																						String cancelUrl,
			@Pattern(regexp = Constant.REGEX_URL, message = "successUrl must be a valid HTTP or HTTPS URL") 																					String successUrl,
			@NotNull(message = "totalAmount is required") @Positive(message = "totalAmount must be greater than zero") 																			Long totalAmount,
			@NotBlank(message = "currency is required") @Pattern(regexp = Constant.REGEX_CURRENCY, message = "currency must be a 3-letter uppercase currency code") 							String currency,
			@Valid 																																												List<LineItem> order) {
		public record LineItem(
				@NotBlank(message = "line item name is required") @Size(max = 200, message = "line item name must not exceed 200 characters") 													String name,
				@NotNull(message = "line item quantity is required") @Positive(message = "line item quantity must be greater than zero") 														Integer quantity,
				@NotBlank(message = "line item currency is required") @Pattern(regexp = Constant.REGEX_CURRENCY, message = "line item currency must be a 3-letter uppercase currency code") 	String currency,
				@NotNull(message = "line item amount is required") @Positive(message = "line item amount must be greater than zero") 															Long amount) {}
	}
	public record EndUser(
			@NotBlank(message = "endUserId is required") @Size(max = 128, message = "endUserId must not exceed 128 characters")
			@Pattern(regexp = "^[A-Za-z0-9][A-Za-z0-9._:-]*$", message = "endUserId must start with a letter or digit and contain only letters, digits, '.', '_', ':' or '-'") 					String endUserId,
			@Size(max = 100, message = "firstName must not exceed 100 characters") 																												String firstName,
			@Size(max = 100, message = "lastName must not exceed 100 characters") 																												String lastName,
			@Email(message = "email must be a valid email address") @Size(max = 254, message = "email must not exceed 254 characters") 															String email,
			@Positive(message = "phone must be greater than zero") @Digits(integer = 15, fraction = 0, message = "phone must contain no more than 15 digits") 									Long phone,
			@Pattern(regexp = "^[A-Z]{2}$", message = "country must be a 2-letter uppercase country code") 																						String country,
			@Pattern(regexp = "^[A-Za-z]{2,8}(?:-[A-Za-z0-9]{1,8})*$", message = "locale must be a valid language tag such as en or en-US") 													String locale) {
	}
}