package com.h4rsh_prog.payment_validation_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.LogoutFilter;

import com.h4rsh_prog.payment_validation_service.security.HmacAuthenticationFilter;
import com.h4rsh_prog.payment_validation_service.security.HmacValidationFilter;
import com.h4rsh_prog.payment_validation_service.security.HttpServletRequestCacheFilter;
import com.h4rsh_prog.payment_validation_service.util.JsonUtil;
import com.h4rsh_prog.payment_validation_service.v1.service.interfaces.HmacSHA256Service;

@Configuration
public class SecurityConfig {
    private final JsonUtil jsonUtil;
    private final HmacSHA256Service hmacSHA256Service;

    SecurityConfig(HmacSHA256Service hmacSHA256Service, JsonUtil jsonUtil) {
        this.hmacSHA256Service = hmacSHA256Service;
        this.jsonUtil = jsonUtil;
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterAfter(new HttpServletRequestCacheFilter(), LogoutFilter.class)
                .addFilterAfter(
                        new HmacValidationFilter(jsonUtil, new HmacAuthenticationFilter(this.hmacSHA256Service, this.jsonUtil)),
                        HttpServletRequestCacheFilter.class);

        return http.build();
    }
}
