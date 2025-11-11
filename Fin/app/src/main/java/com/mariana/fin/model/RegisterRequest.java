package com.mariana.fin.model;

public class RegisterRequest {
    private String name;
    private String phone;

    public RegisterRequest() {}

    public RegisterRequest(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}