package com.h4rsh_prog.payment_validation_service.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.LogoutFilter;
import org.springframework.security.web.session.DisableEncodeUrlFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import com.h4rsh_prog.payment_validation_service.security.filter.ErrorHandlingFilter;
import com.h4rsh_prog.payment_validation_service.security.filter.HmacAuthenticationFilter;
import com.h4rsh_prog.payment_validation_service.security.filter.HmacValidationFilter;
import com.h4rsh_prog.payment_validation_service.security.filter.HttpServletRequestCacheFilter;
import com.h4rsh_prog.payment_validation_service.util.JsonUtil;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.HmacSHA256Service;

@Configuration
public class SecurityConfig {
    private final JsonUtil jsonUtil;
    private final HmacSHA256Service hmacSHA256Service;
    private final HandlerExceptionResolver handlerExceptionResolver;

    SecurityConfig(
                HmacSHA256Service hmacSHA256Service,
                JsonUtil jsonUtil,
                @Qualifier("handlerExceptionResolver") HandlerExceptionResolver handlerExceptionResolver) {
        this.hmacSHA256Service = hmacSHA256Service;
        this.jsonUtil = jsonUtil;
        this.handlerExceptionResolver = handlerExceptionResolver;
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/error", "/actuator/**").permitAll()
                        .anyRequest().authenticated())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                
                .addFilterAfter(new ErrorHandlingFilter(handlerExceptionResolver), DisableEncodeUrlFilter.class)
                .addFilterAfter(new HttpServletRequestCacheFilter(), LogoutFilter.class)
                .addFilterAfter(
                        new HmacValidationFilter(jsonUtil, new HmacAuthenticationFilter(this.hmacSHA256Service, this.jsonUtil)),
                        HttpServletRequestCacheFilter.class);

        return http.build();
    }
}
