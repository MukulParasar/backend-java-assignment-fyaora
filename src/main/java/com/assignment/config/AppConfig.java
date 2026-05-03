package com.assignment.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Spring configuration class that declares shared infrastructure beans.
 */
@Configuration
public class AppConfig {

    /**
     * Provides a {@link RestTemplate} for making HTTP calls to external APIs.
     * Declared as a bean so it can be injected and mocked in tests.
     *
     * @return a default {@link RestTemplate} instance
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
