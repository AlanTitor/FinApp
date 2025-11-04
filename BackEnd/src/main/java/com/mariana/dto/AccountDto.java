package com.mariana.dto;

import java.math.BigDecimal;

public class AccountDto {
    private String name;
    private String currency;
    private BigDecimal balance;

    public AccountDto() {}

    public AccountDto(String name, String currency, BigDecimal balance) {
        this.name = name;
        this.currency = currency;
        this.balance = balance;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}