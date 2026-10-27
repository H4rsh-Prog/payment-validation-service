package com.h4rsh_prog.payment_validation_service.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.web.filter.OncePerRequestFilter;

import com.h4rsh_prog.payment_validation_service.constant.Constant;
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
        log.info("SKIPPING HMAC-AUTH-FILTER? : {}",
                !("/v1/payments".equals(request.getServletPath()) && "POST".equals(request.getMethod())));
        return !("/v1/payments".equals(request.getServletPath()) && "POST".equals(request.getMethod()));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        try {
            ValidationUtil.validate(request.getHeader(Constant.HMAC_HEADER));
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing HMAC signature.");
            return;
        }

        String payload = new String(request.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        try {
            ValidationUtil.validate(payload);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing Request Body.");
            return;
        }
        try {
            jsonUtil.toCanonicalJson(payload);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Request body must contain valid JSON");
            return;
        }

        hmacAuthenticationFilter.doFilter(request, response, filterChain);
    }

}
