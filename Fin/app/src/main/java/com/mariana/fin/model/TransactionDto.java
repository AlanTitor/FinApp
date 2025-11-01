package com.mariana.fin.model;

import java.math.BigDecimal;

public class TransactionDto {
    private Long accountId;
    private Long categoryId;
    private BigDecimal amount;
    private String type;
    private String description;

    public TransactionDto() {}

    // Конструктор с параметрами
    public TransactionDto(Long accountId, Long categoryId, BigDecimal amount, String type, String description) {
        this.accountId = accountId;
        this.categoryId = categoryId;
        this.amount = amount;
        this.type = type;
        this.description = description;
    }

    // Геттеры
    public Long getAccountId() { return accountId; }
    public Long getCategoryId() { return categoryId; }
    public BigDecimal getAmount() { return amount; }
    public String getType() { return type; }
    public String getDescription() { return description; }

    // Сеттеры
    public void setAccountId(Long accountId) { this.accountId = accountId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public void setType(String type) { this.type = type; }
    public void setDescription(String description) { this.description = description; }
}
