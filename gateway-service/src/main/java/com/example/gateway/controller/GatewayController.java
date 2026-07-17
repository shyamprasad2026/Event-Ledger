package com.example.gateway.controller;

import com.example.gateway.dto.ErrorResponse;
import com.example.gateway.dto.EventResponse;
import com.example.gateway.dto.EventSubmissionRequest;
import com.example.gateway.service.GatewayEventService;
import com.example.gateway.service.TracingContext;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.ResourceAccessException;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping
public class GatewayController {
    private static final Logger log = LoggerFactory.getLogger(GatewayController.class);

    private final GatewayEventService service;
    private final TracingContext tracingContext;

    public GatewayController(GatewayEventService service, TracingContext tracingContext) {
        this.service = service;
        this.tracingContext = tracingContext;
    }

    @PostMapping("/events")
    public ResponseEntity<?> submitEvent(@Valid @RequestBody EventSubmissionRequest request) {
        String traceId = Optional.ofNullable(tracingContext.createTraceId()).orElse("n/a");
        log.info("gateway.received_event traceId={} accountId={}", traceId, request.accountId());
        try {
            EventResponse response = service.submitEvent(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (ResourceAccessException ex) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErrorResponse(Instant.now(), 503, "Account Service unavailable", "/events"));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(new ErrorResponse(Instant.now(), 400, ex.getMessage(), "/events"));
        }
    }

    @GetMapping("/events/{id}")
    public ResponseEntity<?> getEvent(@PathVariable String id) {
        String traceId = Optional.ofNullable(tracingContext.getTraceId()).orElse("n/a");
        log.info("gateway.get_event traceId={} eventId={}", traceId, id);
        try {
            return ResponseEntity.ok(service.getEvent(id));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(Instant.now(), 404, ex.getMessage(), "/events/" + id));
        }
    }

    @GetMapping("/events")
    public ResponseEntity<List<EventResponse>> listEvents(@RequestParam String account) {
        String traceId = Optional.ofNullable(tracingContext.getTraceId()).orElse("n/a");
        log.info("gateway.list_events traceId={} accountId={}", traceId, account);
        return ResponseEntity.ok(service.listEvents(account));
    }

    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(java.util.Map.of("service", "gateway-service", "status", "UP"));
    }
}
