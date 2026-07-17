package com.example.gateway.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {
    @Bean
    public Counter eventSubmissionCounter(MeterRegistry registry) {
        return Counter.builder("events.submitted")
            .description("Number of submitted events")
            .register(registry);
    }
}
