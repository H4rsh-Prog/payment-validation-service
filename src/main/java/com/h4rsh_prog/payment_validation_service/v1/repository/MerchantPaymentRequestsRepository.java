package com.h4rsh_prog.payment_validation_service.v1.repository;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;

import com.h4rsh_prog.payment_validation_service.v1.repository.entity.MerchantPaymentRequestsEntity;

public interface MerchantPaymentRequestsRepository extends JpaRepository<MerchantPaymentRequestsEntity, Long> {    
    long countByEndUserIdAndCreatedAtAfter(String endUserId, LocalDateTime starDateTime);
}
