package com.h4rsh_prog.payment_validation_service.v1.service.impl.validator;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.h4rsh_prog.payment_validation_service.constant.ErrorEnum;
import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentRequest;
import com.h4rsh_prog.payment_validation_service.v1.repository.MerchantPaymentRequestsRepository;
import com.h4rsh_prog.payment_validation_service.v1.repository.entity.MerchantPaymentRequestsEntity;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.Validator;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class DuplicateTxnReference implements Validator {
    private final MerchantPaymentRequestsRepository merchantPaymentRequestsRepository;

    @Override
    public void validate(PaymentRequest request) {
        try {
            merchantPaymentRequestsRepository.save(
                new MerchantPaymentRequestsEntity(
                    request.user().endUserId(),
                    request.payment().merchantTxnRef(),
                    request.toString()
                )
            );
        } catch (DataIntegrityViolationException e) {
            throw ErrorEnum.DUPLICATE_TXN_REFERNCE.getError();
        }
    }
}
