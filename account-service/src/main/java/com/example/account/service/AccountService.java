package com.example.account.service;

import com.example.account.dto.AccountSummaryResponse;
import com.example.account.dto.TransactionRequest;
import com.example.account.dto.TransactionResponse;
import com.example.account.entity.AccountEntity;
import com.example.account.entity.TransactionEntity;
import com.example.account.repository.AccountRepository;
import com.example.account.repository.TransactionRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AccountService {
    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final ObjectMapper objectMapper;

    public AccountService(AccountRepository accountRepository, TransactionRepository transactionRepository, ObjectMapper objectMapper) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public TransactionResponse applyTransaction(String accountId, TransactionRequest request) {
        validate(request);
        AccountEntity account = accountRepository.findById(accountId).orElseGet(() -> accountRepository.save(new AccountEntity(accountId)));
        Optional<TransactionEntity> existing = transactionRepository.findById(request.eventId());
        if (existing.isPresent()) {
            return toResponse(account, existing.get());
        }

        BigDecimal amount = request.amount();
        if ("DEBIT".equalsIgnoreCase(request.type())) {
            amount = amount.negate();
        }
        BigDecimal newBalance = account.getBalance().add(amount);
        account.setBalance(newBalance);
        TransactionEntity transaction = new TransactionEntity(request.eventId(), account, request.type().toUpperCase(), request.amount(),
            request.currency().toUpperCase(), request.eventTimestamp(), "APPLIED", serializeMetadata(request.metadata()));
        transactionRepository.save(transaction);
        account.addTransaction(transaction);
        accountRepository.save(account);
        log.info("account.applied_transaction accountId={} eventId={} balance={}", accountId, request.eventId(), newBalance);
        return toResponse(account, transaction);
    }

    public AccountSummaryResponse getAccount(String accountId) {
        AccountEntity account = accountRepository.findById(accountId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
        List<TransactionResponse.TransactionRecord> transactions = transactionRepository.findByAccount_AccountIdOrderByEventTimestampAsc(accountId)
            .stream()
            .map(this::toRecord)
            .sorted(Comparator.comparing(TransactionResponse.TransactionRecord::eventTimestamp))
            .toList();
        return new AccountSummaryResponse(accountId, account.getBalance(), transactions);
    }

    public BigDecimal getBalance(String accountId) {
        return accountRepository.findById(accountId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"))
            .getBalance();
    }

    private void validate(TransactionRequest request) {
        if (request.type() == null || (!"CREDIT".equalsIgnoreCase(request.type()) && !"DEBIT".equalsIgnoreCase(request.type()))) {
            throw new IllegalArgumentException("type must be CREDIT or DEBIT");
        }
        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        if (request.currency() == null || request.currency().isBlank()) {
            throw new IllegalArgumentException("currency is required");
        }
    }

    private String serializeMetadata(Map<String, Object> metadata) {
        try {
            return objectMapper.writeValueAsString(metadata == null ? Map.of() : metadata);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    private TransactionResponse toResponse(AccountEntity account, TransactionEntity transaction) {
        return new TransactionResponse(account.getAccountId(), account.getBalance(),
            List.of(toRecord(transaction)), Map.of());
    }

    private TransactionResponse.TransactionRecord toRecord(TransactionEntity transaction) {
        return new TransactionResponse.TransactionRecord(transaction.getEventId(), transaction.getType(), transaction.getAmount(),
            transaction.getCurrency(), transaction.getEventTimestamp(), transaction.getStatus(), parseMetadata(transaction.getMetadata()));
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
