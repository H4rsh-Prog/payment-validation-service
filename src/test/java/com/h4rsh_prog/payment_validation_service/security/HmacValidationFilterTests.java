package com.h4rsh_prog.payment_validation_service.security;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.h4rsh_prog.payment_validation_service.constant.Constant;
import com.h4rsh_prog.payment_validation_service.constant.ErrorEnum;
import com.h4rsh_prog.payment_validation_service.exception.dto.Error;
import com.h4rsh_prog.payment_validation_service.security.filter.HmacAuthenticationFilter;
import com.h4rsh_prog.payment_validation_service.security.filter.HmacValidationFilter;
import com.h4rsh_prog.payment_validation_service.util.JsonUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import tools.jackson.databind.json.JsonMapper;

class HmacValidationFilterTests {
    private JsonUtil jsonUtil;
    private HmacAuthenticationFilter hmacAuthenticationFilter;
    private HmacValidationFilter filter;

    @BeforeEach
    void setUp() {
        jsonUtil = new JsonUtil(JsonMapper.builder().build());
        hmacAuthenticationFilter = mock(HmacAuthenticationFilter.class);
        filter = new HmacValidationFilter(jsonUtil, hmacAuthenticationFilter);
    }

    @Test
    void rejectsMissingHmacHeader() throws ServletException, IOException {
        Error error = assertThrows(Error.class, () -> runFilter(requestWithBody("{}")));

        assertSame(ErrorEnum.HMAC_MISSING_HEADER.getError(), error);
        verify(hmacAuthenticationFilter, never()).doFilter(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void rejectsBlankHmacHeaderAsMissingSignature() {
        MockHttpServletRequest request = requestWithBody("{}");
        request.addHeader(Constant.HMAC_HEADER, " \t");

        Error error = assertThrows(Error.class, () -> runFilter(request));

        assertSame(ErrorEnum.HMAC_MISSING_SIGNATURE.getError(), error);
    }

    @Test
    void rejectsEmptyAndWhitespacePayloads() {
        for (String payload : List.of("", " \t\n")) {
            MockHttpServletRequest request = requestWithBody(payload);
            request.addHeader(Constant.HMAC_HEADER, "signature");

            Error error = assertThrows(Error.class, () -> runFilter(request));

            assertSame(ErrorEnum.HMAC_MISSING_PAYLOAD.getError(), error);
        }
    }

    @Test
    void rejectsMalformedJsonAsInvalidPayload() {
        MockHttpServletRequest request = requestWithBody("{invalid");
        request.addHeader(Constant.HMAC_HEADER, "signature");

        Error error = assertThrows(Error.class, () -> runFilter(request));

        assertSame(ErrorEnum.HMAC_INVALID_PAYLOAD.getError(), error);
    }

    @Test
    void mapsNullPointerFromJsonCanonicalizationToInvalidPayload() {
        JsonUtil failingJsonUtil = mock(JsonUtil.class);
        when(failingJsonUtil.toCanonicalJson("{}"))
                .thenThrow(new NullPointerException("canonicalization failed"));
        HmacValidationFilter filterWithFailingJsonUtil = new HmacValidationFilter(
                failingJsonUtil, hmacAuthenticationFilter);
        MockHttpServletRequest request = requestWithBody("{}");
        request.addHeader(Constant.HMAC_HEADER, "signature");

        Error error = assertThrows(Error.class, () -> runFilter(filterWithFailingJsonUtil, request));

        assertSame(ErrorEnum.HMAC_INVALID_PAYLOAD.getError(), error);
    }

    @Test
    void delegatesValidRequestToAuthenticationFilter() throws ServletException, IOException {
        MockHttpServletRequest request = requestWithBody("{\"amount\":100}");
        request.addHeader(Constant.HMAC_HEADER, "signature");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (filterRequest, filterResponse) -> { };

        filter.doFilter(request, response, chain);

        verify(hmacAuthenticationFilter).doFilter(request, response, chain);
    }

    @Test
    void skipsRequestsOutsidePaymentPostEndpoint() throws ServletException, IOException {
        MockHttpServletRequest otherPath = requestWithBody("{}");
        otherPath.setServletPath("/v1/refunds");
        MockHttpServletRequest otherMethod = requestWithBody("{}");
        otherMethod.setMethod("GET");

        for (MockHttpServletRequest request : List.of(otherPath, otherMethod)) {
            boolean[] chainInvoked = { false };
            filter.doFilter(request, new MockHttpServletResponse(), (filterRequest, filterResponse) -> chainInvoked[0] = true);
            assertTrue(chainInvoked[0]);
        }

        verify(hmacAuthenticationFilter, never()).doFilter(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    private void runFilter(MockHttpServletRequest request) throws ServletException, IOException {
        runFilter(filter, request);
    }

    private void runFilter(HmacValidationFilter validationFilter, MockHttpServletRequest request)
            throws ServletException, IOException {
        validationFilter.doFilter(request, new MockHttpServletResponse(), (filterRequest, filterResponse) -> { });
    }

    private MockHttpServletRequest requestWithBody(String body) {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/v1/payments");
        request.setServletPath("/v1/payments");
        request.setContent(body.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return request;
    }
}