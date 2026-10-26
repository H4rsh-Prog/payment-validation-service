package com.h4rsh_prog.payment_validation_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.LogoutFilter;

import com.h4rsh_prog.payment_validation_service.security.HmacAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final HmacAuthenticationFilter hmacAuthenticationFilter;

    SecurityConfig(HmacAuthenticationFilter hmacAuthenticationFilter) {
        this.hmacAuthenticationFilter = hmacAuthenticationFilter;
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
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .addFilterAfter(
                this.hmacAuthenticationFilter,
                LogoutFilter.class
            );

        return http.build();
    }
}
