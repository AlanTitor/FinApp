package com.mariana.fin.model;

import java.util.List;

public class AuthResponse {
    private String token;
    private String error;
    private String name;
    private String phone;
    private List<String> roles;

    public AuthResponse() {}

    public AuthResponse(String token, String name, String phone, List<String> roles) {
        this.token = token;
        this.name = name;
        this.phone = phone;
        this.roles = roles;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public List<String> getRoles() { return roles; }
    public void setRoles(List<String> roles) { this.roles = roles; }
}