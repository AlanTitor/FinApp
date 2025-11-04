package com.mariana.fin.model;

public class RegisterRequest {
    private String username; // optional (оставил для совместимости)
    private String password; // optional
    private String email;    // optional
    private String fullName;
    private String phone;

    public RegisterRequest() {}

    public RegisterRequest(String fullName, String phone) {
        this.fullName = fullName;
        this.phone = phone;
    }

    // getters / setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
