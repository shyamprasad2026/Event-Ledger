package com.example.account.dto;

import java.math.BigDecimal;
import java.util.List;

public record AccountSummaryResponse(String accountId, BigDecimal balance, List<TransactionResponse.TransactionRecord> transactions) {
}
