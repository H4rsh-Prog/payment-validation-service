package com.h4rsh_prog.payment_validation_service.v1.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.h4rsh_prog.payment_validation_service.v1.repository.entity.MerchantPaymentRequestsEntity;

public interface MerchantPaymentRequestsRepository extends JpaRepository<MerchantPaymentRequestsEntity, Long> {
    
}
