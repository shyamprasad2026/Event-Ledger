package com.example.account.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

public record TransactionRequest(
    @NotBlank(message = "eventId is required") String eventId,
    @NotBlank(message = "type is required") String type,
    @NotNull(message = "amount is required") @Positive(message = "amount must be positive") BigDecimal amount,
    @NotBlank(message = "currency is required") String currency,
    @NotNull(message = "eventTimestamp is required") Instant eventTimestamp,
    Map<String, Object> metadata
) {
}
