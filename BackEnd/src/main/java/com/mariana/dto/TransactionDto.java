package com.mariana.dto;

import java.math.BigDecimal;

public class TransactionDto {
    private Long accountId;
    private Long categoryId;
    private BigDecimal amount;
    private String type; // INCOME or EXPENSE
    private String description;

    public TransactionDto() {}

    public Long getAccountId() { return accountId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
