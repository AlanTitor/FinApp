package com.mariana.fin.model;

import java.math.BigDecimal;

public class Transaction {
    private Long id;
    private Account account;
    private User user;
    private Category category;
    private BigDecimal amount;
    private String type; // INCOME или EXPENSE
    private String description;
    private String createdAt; // ✅ Добавьте это поле

    public Transaction() {}

    public Transaction(Account account, User user, Category category, BigDecimal amount, String type, String description) {
        this.account = account;
        this.user = user;
        this.category = category;
        this.amount = amount;
        this.type = type;
        this.description = description;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    // ✅ Добавьте этот метод
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}