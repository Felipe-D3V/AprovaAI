package com.aprovaai.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class EnemApiConfig {

    @Bean
    public RestClient enemRestClient() {

        return RestClient.builder()
                .baseUrl("https://api.enem.dev")
                .build();
    }
}
