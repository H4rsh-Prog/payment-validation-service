package com.h4rsh_prog.payment_validation_service.security.filter;

import java.io.IOException;

import org.springframework.web.filter.OncePerRequestFilter;

import com.h4rsh_prog.payment_validation_service.http.CachedBodyHttpServletRequest;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class HttpServletRequestCacheFilter extends OncePerRequestFilter{

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
                filterChain.doFilter(new CachedBodyHttpServletRequest(request), response);
    }

}
