package com.mariana.dto;

public class AuthResponse {
    private String token;
    private String error;
    private String name;  // ✅ Добавили имя пользователя
    private String phone; // ✅ Добавили телефон

    public AuthResponse() {}

    public AuthResponse(String token) {
        this.token = token;
    }

    public AuthResponse(String token, String error) {
        this.token = token;
        this.error = error;
    }

    public AuthResponse(String token, String name, String phone) {
        this.token = token;
        this.name = name;
        this.phone = phone;
    }

    // Геттеры и сеттеры
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}