package com.h4rsh_prog.payment_validation_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class BeanConfig {
    
	@Bean
	RestClient getRestClient(RestClient.Builder builder) {
		return builder.build();
	}
}
