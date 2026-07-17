package com.example.gateway.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public record EventSubmissionRequest(
    @NotBlank(message = "eventId is required") String eventId,
    @NotBlank(message = "accountId is required") String accountId,
    @NotBlank(message = "type is required") String type,
    @NotNull(message = "amount is required") @Positive(message = "amount must be positive") BigDecimal amount,
    @NotBlank(message = "currency is required") String currency,
    @NotNull(message = "eventTimestamp is required") Instant eventTimestamp,
    Map<String, Object> metadata
) {
}
