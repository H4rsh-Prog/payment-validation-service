package com.h4rsh_prog.payment_validation_service.v1.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.h4rsh_prog.payment_validation_service.constant.Constant;
import com.h4rsh_prog.payment_validation_service.util.JsonUtil;
import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentRequest;
import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentResponse;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.HmacSHA256Service;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.PaymentService;

import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.json.JsonMapper;

@RestController
@RequestMapping("/v1/payments")
@Slf4j 
public class PaymentController { 
    private final PaymentService paymentService;
    private final JsonMapper jsonMapper;
    private final HmacSHA256Service hmacSHA256Service;
    private final JsonUtil jsonUtil;

    public PaymentController(
        PaymentService paymentService,
        JsonMapper jsonMapper,
        HmacSHA256Service hmacSHA256Service,
        JsonUtil jsonUtil
    ) {
        this.paymentService = paymentService;
        this.jsonMapper = jsonMapper;
        this.hmacSHA256Service = hmacSHA256Service;
        this.jsonUtil = jsonUtil;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(
        @RequestBody PaymentRequest request,
        @RequestHeader(Constant.HMAC_HEADER) String hmacSignature
    ) {
        log.info("Starting payment creation service call: req=\n{}",
            jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsString(request));
        
        //NOT ADDING VERIFICATION LOGIC TO PAYMENT SERVICE BECAUSE IT IS PLANNED TO BE IMPLEMENTED AS A FILTER

        hmacSHA256Service.verifySignature(jsonUtil.toCanonicalJson(jsonUtil.toJsonString(request)), hmacSignature);
        PaymentResponse response = paymentService.createPayment(request);
        
        log.info("Payment creation service call completed: res=\n{}",
            jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsString(response));
        return ResponseEntity.accepted().body(response);
    }
}