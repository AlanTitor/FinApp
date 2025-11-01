package com.mariana.fin.model;

public class AuthResponse {
    private String token;
    private long expiresIn;

    public AuthResponse() {}
    public String getToken() { return token; }
    public long getExpiresIn() { return expiresIn; }
    public void setToken(String token) { this.token = token; }
    public void setExpiresIn(long expiresIn) { this.expiresIn = expiresIn; }
}
