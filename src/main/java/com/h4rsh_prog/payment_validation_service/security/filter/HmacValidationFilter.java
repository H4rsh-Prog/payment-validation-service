package com.h4rsh_prog.payment_validation_service.security.filter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.web.filter.OncePerRequestFilter;

import com.h4rsh_prog.payment_validation_service.constant.Constant;
import com.h4rsh_prog.payment_validation_service.constant.ErrorEnum;
import com.h4rsh_prog.payment_validation_service.exception.dto.Error;
import com.h4rsh_prog.payment_validation_service.util.JsonUtil;
import com.h4rsh_prog.payment_validation_service.util.ValidationUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class HmacValidationFilter extends OncePerRequestFilter {
    private final JsonUtil jsonUtil;
    private final HmacAuthenticationFilter hmacAuthenticationFilter;

    public HmacValidationFilter(JsonUtil jsonUtil, HmacAuthenticationFilter hmacAuthenticationFilter) {
        this.jsonUtil = jsonUtil;
        this.hmacAuthenticationFilter = hmacAuthenticationFilter;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        boolean skip = !("/v1/payments".equals(request.getServletPath()) && "POST".equals(request.getMethod()));
        log.info("SKIPPING HMAC-AUTH-FILTER? : {}", skip);
        return skip;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        try {
            ValidationUtil.validate(request.getHeader(Constant.HMAC_HEADER));
        } catch (Error error) {
            if (ErrorEnum.VALIDATION_VALUE_NULL.getError().getCode().equals(error.getCode())) {
                throw ErrorEnum.HMAC_MISSING_HEADER.getError();
            }
            throw ErrorEnum.HMAC_MISSING_SIGNATURE.getError();
        }

        String payload = new String(request.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        try {
            ValidationUtil.validate(payload);
        } catch (Error e) {
            throw ErrorEnum.HMAC_MISSING_PAYLOAD.getError();
        }

        try {
            jsonUtil.toCanonicalJson(payload);
        } catch (Error e) {
            throw ErrorEnum.HMAC_INVALID_PAYLOAD.getError();
        }

        hmacAuthenticationFilter.doFilter(request, response, filterChain);
    }

}
