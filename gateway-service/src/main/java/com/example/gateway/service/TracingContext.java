package com.example.gateway.service;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class TracingContext {
    public String createTraceId() {
        String traceId = UUID.randomUUID().toString();
        MDC.put("traceId", traceId);
        return traceId;
    }

    public String getTraceId() {
        return MDC.get("traceId");
    }
}
