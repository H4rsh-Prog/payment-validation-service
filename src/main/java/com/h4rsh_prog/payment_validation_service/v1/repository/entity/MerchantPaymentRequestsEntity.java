package com.h4rsh_prog.payment_validation_service.v1.repository.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;

@Data
@Entity
@Table(
		name = "merchant_payment_requests",
		schema = "pis_validation_ms",
		uniqueConstraints = @UniqueConstraint(
				name = "uk_merchant_txn_reference",
				columnNames = "merchant_txn_reference"))
public class MerchantPaymentRequestsEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@Column(name = "end_user_id", length = 100)
	private String endUserId;

	@Column(name = "merchant_txn_reference", nullable = false, length = 100)
	private String merchantTxnReference;

	@Column(name = "transaction_request", columnDefinition = "TEXT")
	private String transactionRequest;

	@Column(name = "created_at", nullable = false, insertable = false, updatable = false,
			columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
	private LocalDateTime createdAt;

	@Column(name = "updated_at", nullable = false, insertable = false, updatable = false,
			columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP")
	private LocalDateTime updatedAt;

    public MerchantPaymentRequestsEntity(String endUserId, String merchantTxnReference, String transactionRequest){
        this.endUserId = endUserId;
        this.merchantTxnReference = merchantTxnReference;
        this.transactionRequest = transactionRequest;
    }
}
