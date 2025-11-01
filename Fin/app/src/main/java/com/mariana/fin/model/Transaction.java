package com.mariana.fin.model;

import java.math.BigDecimal;

public class Transaction {
    private Long id;
    private Account account;
    private User user;
    private Category category;
    private BigDecimal amount;
    private String type;
    private String date;
    private String description;

    public Transaction() {}
    public Long getId() { return id; }
    public Account getAccount() { return account; }
    public BigDecimal getAmount() { return amount; }
    public String getType() { return type; }
    public String getDescription() { return description; }
    public String getDate() { return date; }
    public Category getCategory() { return category; }
    public User getUser() { return user; }
}