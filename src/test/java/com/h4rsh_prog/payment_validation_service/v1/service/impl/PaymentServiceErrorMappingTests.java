package com.h4rsh_prog.payment_validation_service.v1.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;

import com.h4rsh_prog.payment_validation_service.constant.ErrorEnum;
import com.h4rsh_prog.payment_validation_service.exception.dto.Error;
import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentRequest;
import com.h4rsh_prog.payment_validation_service.v1.service.impl.validator.DuplicateTxnReference;

class PaymentServiceErrorMappingTests {
    private Environment environment;
    private ApplicationContext applicationContext;
    private DuplicateTxnReference validator;
    private PaymentServiceImpl paymentService;

    @BeforeEach
    void setUp() {
        environment = mock(Environment.class);
        applicationContext = mock(ApplicationContext.class);
        validator = mock(DuplicateTxnReference.class);
        when(environment.getProperty("validator.rule-check-list", "")).thenReturn("duplicate_txn_reference");
        when(applicationContext.getBean(DuplicateTxnReference.class)).thenReturn(validator);
        paymentService = new PaymentServiceImpl(applicationContext, environment);
    }

    @Test
    void rejectsNullPaymentRequest() {
        Error error = assertThrows(Error.class, () -> paymentService.createPayment(null));

        assertEquals(ErrorEnum.INVALID_REQUEST_BODY.getError().getStatus(), error.getStatus());
    }

    @Test
    void mapsDuplicateReferenceRejectionToPaymentValidationError() {
        doThrow(ErrorEnum.DUPLICATE_TXN_REFERNCE.getError())
                .when(validator).validate(any(PaymentRequest.class));

        Error error = assertThrows(Error.class, () -> paymentService.createPayment(validRequest()));

        assertEquals("1040031", error.getCode());
        assertEquals(ErrorEnum.DUPLICATE_TXN_REFERNCE.getError().getStatus(), error.getStatus());
    }

    @Test
    void mapsUnexpectedValidatorFailureToConfigurationError() {
        doThrow(new IllegalStateException("validator infrastructure failed"))
                .when(validator).validate(any(PaymentRequest.class));

        Error error = assertThrows(Error.class, () -> paymentService.createPayment(validRequest()));

        assertSameError(ErrorEnum.VALIDATOR_CONFIGURATION_FAILURE.getError(), error);
    }

    @Test
    void mapsUnknownValidatorRuleToConfigurationError() {
        when(environment.getProperty("validator.rule-check-list", "")).thenReturn("unknown-rule");

        Error error = assertThrows(Error.class, () -> paymentService.createPayment(validRequest()));

        assertEquals("1050030", error.getCode());
        assertEquals(ErrorEnum.VALIDATOR_CONFIGURATION_FAILURE.getError().getStatus(), error.getStatus());
    }

    @Test
    void mapsMissingValidatorBeanToConfigurationError() {
        doThrow(new NoSuchBeanDefinitionException(DuplicateTxnReference.class))
            .when(applicationContext).getBean(DuplicateTxnReference.class);

        Error error = assertThrows(Error.class, () -> paymentService.createPayment(validRequest()));

        assertEquals("1050030", error.getCode());
        assertEquals(ErrorEnum.VALIDATOR_CONFIGURATION_FAILURE.getError().getStatus(), error.getStatus());
    }

    private PaymentRequest validRequest() {
        return new PaymentRequest(null, null);
    }

    private void assertSameError(Error expected, Error actual) {
        assertEquals(expected.getCode(), actual.getCode());
        assertEquals(expected.getStatus(), actual.getStatus());
    }
}