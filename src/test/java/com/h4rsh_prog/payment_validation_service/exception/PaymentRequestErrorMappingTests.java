package com.h4rsh_prog.payment_validation_service.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.h4rsh_prog.payment_validation_service.v1.controller.PaymentController;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.PaymentService;

import tools.jackson.databind.json.JsonMapper;

class PaymentRequestErrorMappingTests {
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        PaymentController paymentController = new PaymentController(
                mock(PaymentService.class), JsonMapper.builder().build());
        mockMvc = MockMvcBuilders.standaloneSetup(paymentController)
                .setControllerAdvice(new ErrorController())
                .build();
    }

    @Test
    void mapsMalformedPaymentJsonToInvalidRequest() throws Exception {
        mockMvc.perform(post("/v1/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.ErrorCode").value("1040000"));
    }

    @Test
    void mapsMissingPaymentBodyToInvalidRequest() throws Exception {
        mockMvc.perform(post("/v1/payments")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.ErrorCode").value("1040000"));
    }
}