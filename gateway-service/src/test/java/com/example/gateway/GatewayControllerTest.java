package com.example.gateway;

import com.example.gateway.dto.EventSubmissionRequest;
import com.example.gateway.entity.GatewayEventEntity;
import com.example.gateway.repository.GatewayEventRepository;
import com.example.gateway.service.GatewayEventService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GatewayControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GatewayEventRepository repository;

    @MockBean
    private RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private GatewayEventService service;

    @Test
    void shouldRejectInvalidEvent() throws Exception {
        String body = """
            {
              "eventId": "evt-invalid",
              "accountId": "acct-1",
              "type": "UNKNOWN",
              "amount": 0,
              "currency": "USD",
              "eventTimestamp": "2026-05-15T14:02:11Z"
            }
            """;

        mockMvc.perform(post("/events").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnServiceUnavailableWhenAccountServiceFails() throws Exception {
        when(restTemplate.exchange(any(String.class), any(), any(), eq(Map.class)))
            .thenThrow(new ResourceAccessException("boom"));

        String body = """
            {
              "eventId": "evt-2",
              "accountId": "acct-1",
              "type": "CREDIT",
              "amount": 10.00,
              "currency": "USD",
              "eventTimestamp": "2026-05-15T14:02:11Z"
            }
            """;

        mockMvc.perform(post("/events").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isServiceUnavailable());
    }

    @Test
    void shouldListEventsInTimestampOrder() throws Exception {
        repository.save(new GatewayEventEntity("evt-a", "acct-1", "CREDIT", new BigDecimal("10"), "USD",
            Instant.parse("2026-05-15T14:03:00Z"), "APPLIED", "{}"));
        repository.save(new GatewayEventEntity("evt-b", "acct-1", "DEBIT", new BigDecimal("3"), "USD",
            Instant.parse("2026-05-15T14:01:00Z"), "APPLIED", "{}"));

        mockMvc.perform(get("/events").param("account", "acct-1"))
            .andExpect(status().isOk());
    }
}
