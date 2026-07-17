package com.example.account.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public class TransactionResponse {
    private final String accountId;
    private final BigDecimal balance;
    private final List<TransactionRecord> transactions;
    private final Map<String, Object> metadata;

    public TransactionResponse(
            String accountId,
            BigDecimal balance,
            List<TransactionRecord> transactions,
            Map<String, Object> metadata
    ) {
        this.accountId = accountId;
        this.balance = balance;
        this.transactions = transactions;
        this.metadata = metadata;
    }

    public String accountId() {
        return accountId;
    }

    public BigDecimal balance() {
        return balance;
    }

    public List<TransactionRecord> transactions() {
        return transactions;
    }

    public Map<String, Object> metadata() {
        return metadata;
    }

    public static class TransactionRecord {
        private final String eventId;
        private final String type;
        private final BigDecimal amount;
        private final String currency;
        private final Instant eventTimestamp;
        private final String status;
        private final Map<String, Object> metadata;

        public TransactionRecord(
                String eventId,
                String type,
                BigDecimal amount,
                String currency,
                Instant eventTimestamp,
                String status,
                Map<String, Object> metadata
        ) {
            this.eventId = eventId;
            this.type = type;
            this.amount = amount;
            this.currency = currency;
            this.eventTimestamp = eventTimestamp;
            this.status = status;
            this.metadata = metadata;
        }

        public String eventId() {
            return eventId;
        }

        public String type() {
            return type;
        }

        public BigDecimal amount() {
            return amount;
        }

        public String currency() {
            return currency;
        }

        public Instant eventTimestamp() {
            return eventTimestamp;
        }

        public String status() {
            return status;
        }

        public Map<String, Object> metadata() {
            return metadata;
        }
    }
}
