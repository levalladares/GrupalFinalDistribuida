package com.distribuida.app.recommend.config;

import io.micronaut.context.annotation.ConfigurationProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@ConfigurationProperties("openai")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OpenAiConfig {
    private String apiKey;
    private String baseUrl;
    private String model;
}

