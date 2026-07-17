package com.example.gateway.service;

import com.example.gateway.dto.EventResponse;
import com.example.gateway.dto.EventSubmissionRequest;
import com.example.gateway.entity.GatewayEventEntity;
import com.example.gateway.repository.GatewayEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.ResourceAccessException;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class GatewayEventService {
    private static final Logger log = LoggerFactory.getLogger(GatewayEventService.class);

    private final GatewayEventRepository repository;
    private final TracingContext tracingContext;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.account-service.base-url}")
    private String accountServiceBaseUrl;

    public GatewayEventService(GatewayEventRepository repository, TracingContext tracingContext, RestTemplate restTemplate,
                               ObjectMapper objectMapper) {
        this.repository = repository;
        this.tracingContext = tracingContext;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public EventResponse submitEvent(EventSubmissionRequest request) {
        String traceId = Optional.ofNullable(tracingContext.getTraceId()).orElseGet(tracingContext::createTraceId);
        Optional<GatewayEventEntity> existing = repository.findById(request.eventId());
        if (existing.isPresent()) {
            return toResponse(existing.get());
        }

        validate(request);
        String metadataJson = serializeMetadata(request.metadata());
        GatewayEventEntity entity = new GatewayEventEntity(request.eventId(), request.accountId(), request.type().toUpperCase(),
            request.amount(), request.currency().toUpperCase(), request.eventTimestamp(), "ACCEPTED", metadataJson);
        repository.save(entity);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Trace-Id", traceId);
            HttpEntity<Map<String, Object>> httpEntity = new HttpEntity<>(buildAccountPayload(request), headers);
            ResponseEntity<Map> response = restTemplate.exchange(
                accountServiceBaseUrl + "/accounts/" + request.accountId() + "/transactions",
                HttpMethod.POST,
                httpEntity,
                Map.class
            );
            if (!response.getStatusCode().is2xxSuccessful()) {
                entity.setStatus("PENDING_RETRY");
                repository.save(entity);
                throw new IllegalStateException("Account service returned " + response.getStatusCode());
            }
            entity.setStatus("APPLIED");
            repository.save(entity);
        } catch (ResourceAccessException ex) {
            entity.setStatus("ACCOUNT_SERVICE_UNAVAILABLE");
            repository.save(entity);
            throw ex;
        }

        return toResponse(entity);
    }

    public EventResponse getEvent(String eventId) {
        return repository.findById(eventId).map(this::toResponse).orElseThrow(() -> new IllegalArgumentException("Event not found"));
    }

    public List<EventResponse> listEvents(String accountId) {
        return repository.findByAccountIdOrderByEventTimestampAsc(accountId)
            .stream()
            .map(this::toResponse)
            .sorted(Comparator.comparing(EventResponse::eventTimestamp))
            .toList();
    }

    private void validate(EventSubmissionRequest request) {
        if (request.type() == null || (!"CREDIT".equalsIgnoreCase(request.type()) && !"DEBIT".equalsIgnoreCase(request.type()))) {
            throw new IllegalArgumentException("type must be CREDIT or DEBIT");
        }
        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        if (request.currency() == null || request.currency().isBlank()) {
            throw new IllegalArgumentException("currency is required");
        }
        if (request.eventTimestamp() == null) {
            throw new IllegalArgumentException("eventTimestamp is required");
        }
    }

    private Map<String, Object> buildAccountPayload(EventSubmissionRequest request) {
        return Map.of(
            "eventId", request.eventId(),
            "type", request.type().toUpperCase(),
            "amount", request.amount(),
            "currency", request.currency().toUpperCase(),
            "eventTimestamp", request.eventTimestamp(),
            "metadata", request.metadata() == null ? Map.of() : request.metadata()
        );
    }

    private String serializeMetadata(Map<String, Object> metadata) {
        try {
            return objectMapper.writeValueAsString(metadata == null ? Map.of() : metadata);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    private EventResponse toResponse(GatewayEventEntity entity) {
        return new EventResponse(entity.getId(), entity.getAccountId(), entity.getType(), entity.getAmount(), entity.getCurrency(),
            entity.getEventTimestamp(), entity.getStatus(), parseMetadata(entity.getMetadata()));
    }

    private Map<String, Object> parseMetadata(String metadataJson) {
        if (metadataJson == null || metadataJson.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(metadataJson, Map.class);
        } catch (JsonProcessingException e) {
            return Map.of();
        }
    }
}
