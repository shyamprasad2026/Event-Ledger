package com.example.gateway.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

@Entity
@Table(name = "gateway_events")
public class GatewayEventEntity {
    @Id
    private String id;

    @Column(nullable = false)
    private String accountId;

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

    protected GatewayEventEntity() {
    }

    public GatewayEventEntity(String id, String accountId, String type, BigDecimal amount, String currency,
                              Instant eventTimestamp, String status, String metadata) {
        this.id = id;
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.currency = currency;
        this.eventTimestamp = eventTimestamp;
        this.status = status;
        this.metadata = metadata;
    }

    public String getId() { return id; }
    public String getAccountId() { return accountId; }
    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public Instant getEventTimestamp() { return eventTimestamp; }
    public String getStatus() { return status; }
    public String getMetadata() { return metadata; }
    public void setStatus(String status) { this.status = status; }
}
