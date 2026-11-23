package com.h4rsh_prog.payment_validation_service.v1.service.impl.validator;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.h4rsh_prog.payment_validation_service.constant.ErrorEnum;
import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentRequest;
import com.h4rsh_prog.payment_validation_service.v1.repository.MerchantPaymentRequestsRepository;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.Validator;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.ValidatorCache;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class PaymentAttemptThreshold implements Validator {
    private static final String VALIDATION_PARAM_MAX_PAYMENT_THRESHOLD = "max_payment_threshold";
    private static final String VALIDATION_PARAM_DURATION_IN_MINS = "duration_in_mins";
    private static final String VALIDATOR_RULE_NAME = "PAYMENT_ATTEMPT_THRESHOLD";
    private final MerchantPaymentRequestsRepository merchantPaymentRequestsRepository;
    private final ValidatorCache validatorCache;

    @Override
    public void validate(PaymentRequest request) {
        long attemptCount = this.merchantPaymentRequestsRepository.countByEndUserIdAndCreatedAtAfter(
            request.user().endUserId(),
            LocalDateTime.now().minusMinutes(Integer.valueOf(validatorCache.getParam(VALIDATOR_RULE_NAME, VALIDATION_PARAM_DURATION_IN_MINS)))
        );
        if(attemptCount>Integer.valueOf(validatorCache.getParam(VALIDATOR_RULE_NAME, VALIDATION_PARAM_MAX_PAYMENT_THRESHOLD))) {
            throw ErrorEnum.PAYMENT_ATTEMPT_THRESHOLD_REACHED.getError();
        }
    }
    
}
