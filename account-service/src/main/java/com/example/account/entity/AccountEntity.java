package com.example.account.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "accounts")
public class AccountEntity {
    @Id
    private String accountId;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal balance = BigDecimal.ZERO;

    @OneToMany(mappedBy = "account")
    private List<TransactionEntity> transactions = new ArrayList<>();

    protected AccountEntity() {
    }

    public AccountEntity(String accountId) {
        this.accountId = accountId;
    }

    public String getAccountId() { return accountId; }
    public BigDecimal getBalance() { return balance; }
    public List<TransactionEntity> getTransactions() { return transactions; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public void addTransaction(TransactionEntity transaction) { transactions.add(transaction); }
}
