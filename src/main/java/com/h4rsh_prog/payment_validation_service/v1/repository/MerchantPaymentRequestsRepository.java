package com.h4rsh_prog.payment_validation_service.v1.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.h4rsh_prog.payment_validation_service.v1.repository.entity.MerchantPaymentRequests;

public interface MerchantPaymentRequestsRepository extends JpaRepository<MerchantPaymentRequests, Long> {
    
}
