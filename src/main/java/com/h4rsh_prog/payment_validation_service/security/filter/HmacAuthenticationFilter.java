package com.h4rsh_prog.payment_validation_service.security.filter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.h4rsh_prog.payment_validation_service.constant.Constant;
import com.h4rsh_prog.payment_validation_service.security.token.HmacAuthenticationToken;
import com.h4rsh_prog.payment_validation_service.util.JsonUtil;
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
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String incomingSignature = request.getHeader(Constant.HMAC_HEADER);
        
        String payload = new String(request.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        payload = jsonUtil.toCanonicalJson(payload);

        hmacSHA256Service.verifySignature(payload, incomingSignature);
        log.info("HMAC SIGNATURE VERIFIED");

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