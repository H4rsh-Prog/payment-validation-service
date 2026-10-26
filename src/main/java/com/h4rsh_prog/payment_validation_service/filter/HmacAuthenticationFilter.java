package com.h4rsh_prog.payment_validation_service.filter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.h4rsh_prog.payment_validation_service.constant.Constant;
import com.h4rsh_prog.payment_validation_service.util.JsonUtil;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.HmacSHA256Service;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class HmacAuthenticationFilter extends OncePerRequestFilter {
    private final HmacSHA256Service hmacSHA256Service;
    private final JsonUtil jsonUtil;

    public HmacAuthenticationFilter(HmacSHA256Service hmacSHA256Service, JsonUtil jsonUtil) {
        this.hmacSHA256Service = hmacSHA256Service;
        this.jsonUtil = jsonUtil;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        log.info("REQUEST ENTERED HMAC-AUTHENTICATION-FILTER");
        log.info("EXTRACTED HEADER FROM REQUEST");
        String incomingSignature = request.getHeader(Constant.HMAC_HEADER);
        if (incomingSignature == null || incomingSignature.isBlank()) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing HMAC signature");
            return;
        }
        String payload = new String(request.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        log.info("EXTRACTED PAYLOAD FROM REQUEST");
        if (!payload.isBlank() && request.getContentType() != null
                && request.getContentType().toLowerCase().contains("json")) {
            try {
                payload = jsonUtil.toCanonicalJson(payload);
                log.info("PAYLOAD CONVERTED TO CANONICAL FORMAT");
            } catch (IllegalArgumentException exception) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Request body must contain valid JSON");
                return;
            }
        }

        try {
            log.info("CHECKING SIGNATURE VALIDITY");
            hmacSHA256Service.verifySignature(payload, incomingSignature);
            log.info("SIGNATURE VERIFIED");
        } catch (RuntimeException exception) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid HMAC signature");
            return;
        }
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        Authentication auth = UsernamePasswordAuthenticationToken.authenticated(
                "hmac-client", null, List.of());
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        filterChain.doFilter(request, response);
    }
}