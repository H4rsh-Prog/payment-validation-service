package com.h4rsh_prog.payment_validation_service.v1.service.impl.validator;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.h4rsh_prog.payment_validation_service.constant.ErrorEnum;
import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentRequest;
import com.h4rsh_prog.payment_validation_service.v1.repository.MerchantPaymentRequestsRepository;
import com.h4rsh_prog.payment_validation_service.v1.service.impl.validator.cache.ValidatorCache;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.Validator;

@Service 
public class PaymentAttemptThreshold implements Validator {
    private final int durationInMinutes;
    private final int attemptThreshold;

    private final MerchantPaymentRequestsRepository merchantPaymentRequestsRepository;

    PaymentAttemptThreshold(MerchantPaymentRequestsRepository merchantPaymentRequestsRepository){
        Map<String, String> params = ValidatorCache.validatorParams.get("PAYMENT_ATTEMPT_THRESHOLD");
        durationInMinutes = Integer.valueOf(params.get("duration_in_mins"));
        attemptThreshold = Integer.valueOf(params.get("max_payment_threshold"));
        this.merchantPaymentRequestsRepository = merchantPaymentRequestsRepository;
    }

    @Override
    public void validate(PaymentRequest request) {
        long attemptCount = this.merchantPaymentRequestsRepository.countByEndUserIdAndCreatedAtAfter(
            request.user().endUserId(),
            LocalDateTime.now().minusMinutes(durationInMinutes)
        );
        if(attemptCount>attemptThreshold) {
            throw ErrorEnum.PAYMENT_ATTEMPT_THRESHOLD_REACHED.getError();
        }
    }
    
}
