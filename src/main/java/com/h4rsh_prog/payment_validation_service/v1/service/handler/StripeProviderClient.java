package com.h4rsh_prog.payment_validation_service.v1.service.handler;

import com.h4rsh_prog.payment_validation_service.util.JsonUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.h4rsh_prog.payment_validation_service.v1.dto.PaymentRequest;
import com.h4rsh_prog.payment_validation_service.v1.dto.StripeProviderCheckoutSessionResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor 
public class StripeProviderClient {
    private final JsonUtil jsonUtil;
    private final RestClient restClient;
    @Value("${uri.stripe-provider}") private String URL;

    public ResponseEntity<StripeProviderCheckoutSessionResponse> makeCheckoutSessionHttpCall(PaymentRequest request) {
        HttpHeaders usecaseHeaders = new HttpHeaders();
		usecaseHeaders.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> response = restClient.post()
            .uri(URL+"/v1/checkout/sessions")
            .headers( headers -> {
                headers.addAll(usecaseHeaders);
            })
            .body(jsonUtil.toJsonString(request.payment()))
            .retrieve().toEntity(String.class);

        StripeProviderCheckoutSessionResponse checkoutSessionResponse = jsonUtil.deserialize(response.getBody(), StripeProviderCheckoutSessionResponse.class);
        return ResponseEntity.status(response.getStatusCode()).body(checkoutSessionResponse);
    }
}
