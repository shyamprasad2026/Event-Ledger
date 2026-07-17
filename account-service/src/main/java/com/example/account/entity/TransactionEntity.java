package com.example.account.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transactions")
public class TransactionEntity {
    @Id
    private String eventId;

    @ManyToOne
    @JoinColumn(name = "account_id")
    private AccountEntity account;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(nullable = false)
    private String currency;

    @Column(nullable = false)
    private Instant eventTimestamp;

    @Column(nullable = false)
    private String status;

    @Column(columnDefinition = "CLOB")
    private String metadata;

    protected TransactionEntity() {
    }

    public TransactionEntity(String eventId, AccountEntity account, String type, BigDecimal amount, String currency,
                             Instant eventTimestamp, String status, String metadata) {
        this.eventId = eventId;
        this.account = account;
        this.type = type;
        this.amount = amount;
        this.currency = currency;
        this.eventTimestamp = eventTimestamp;
        this.status = status;
        this.metadata = metadata;
    }

    public String getEventId() { return eventId; }
    public AccountEntity getAccount() { return account; }
    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public Instant getEventTimestamp() { return eventTimestamp; }
    public String getStatus() { return status; }
    public String getMetadata() { return metadata; }
}
