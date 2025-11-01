package com.mariana.fin.model;

import java.math.BigDecimal;

public class Account {
    private Long id;
    private String name;
    private String currency;
    private BigDecimal balance;

    public Account() {}
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCurrency() { return currency; }
    public BigDecimal getBalance() { return balance; }
}