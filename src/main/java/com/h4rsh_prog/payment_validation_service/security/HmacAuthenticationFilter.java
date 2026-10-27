package com.h4rsh_prog.payment_validation_service.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.h4rsh_prog.payment_validation_service.constant.Constant;
import com.h4rsh_prog.payment_validation_service.util.JsonUtil;
import com.h4rsh_prog.payment_validation_service.util.ValidationUtil;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.HmacSHA256Service;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class HmacAuthenticationFilter extends OncePerRequestFilter {
    private final HmacSHA256Service hmacSHA256Service;
    private final JsonUtil jsonUtil;    

    public HmacAuthenticationFilter(HmacSHA256Service hmacSHA256Service, JsonUtil jsonUtil) {
        this.hmacSHA256Service = hmacSHA256Service;
        this.jsonUtil = jsonUtil;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        log.info("SKIPPING HMAC-AUTH-FILTER? : {}",!("/v1/payments".equals(request.getServletPath()) && "POST".equals(request.getMethod())));
        return !("/v1/payments".equals(request.getServletPath()) && "POST".equals(request.getMethod()));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        log.info("REQUEST ENTERED HMAC-AUTHENTICATION-FILTER");
        log.info("EXTRACTED HEADER FROM REQUEST");

        String incomingSignature = request.getHeader(Constant.HMAC_HEADER);
        try {
            ValidationUtil.validate(incomingSignature);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing HMAC signature");
            return;
        }

        String payload = new String(request.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        log.info("EXTRACTED PAYLOAD FROM REQUEST");

        try {
            ValidationUtil.validate(payload);
            payload = jsonUtil.toCanonicalJson(payload);
            log.info("PAYLOAD CONVERTED TO CANONICAL FORMAT");
        } catch (Exception e) {
            if (e instanceof IllegalArgumentException) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Request body must contain valid JSON");
                return;
            }
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Request body is Empty");
            return;
        }

        try {
            log.info("CHECKING SIGNATURE VALIDITY");
            hmacSHA256Service.verifySignature(payload, incomingSignature);
            log.info("SIGNATURE VERIFIED");
        } catch (RuntimeException exception) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid HMAC signature");
            return;
        }

        setAuthenticatedContext();
        filterChain.doFilter(request, response);
    }

    public void setAuthenticatedContext() {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        Authentication auth = new HmacAuthenticationToken(Constant.MERCHANT_SYSTEM_NAMESAKE, Collections.emptyList());
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
    }
}