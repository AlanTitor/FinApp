package com.mariana.dto;

import java.math.BigDecimal;

public class TransactionDto {
    private Long userId;
    private Long accountId;  // ✅ Это поле должно сериализоваться
    private BigDecimal amount;
    private String type;
    private String description;
    private Long categoryId;

    public TransactionDto() {}

    public TransactionDto(Long userId, Long accountId, BigDecimal amount, String type, String description) {
        this.userId = userId;
        this.accountId = accountId;
        this.amount = amount;
        this.type = type;
        this.description = description;
        this.categoryId = null;
    }

    // ✅ ОБЯЗАТЕЛЬНО НУЖНЫ ВСЕ ГЕТТЕРЫ для Gson!
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Long getAccountId() { return accountId; }  // ✅ Этот геттер критичен!
    public void setAccountId(Long accountId) { this.accountId = accountId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
}