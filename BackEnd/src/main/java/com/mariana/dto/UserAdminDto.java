package com.mariana.dto;

import java.time.LocalDateTime;

public class UserAdminDto {
    private Long id;
    private String username;
    private String fullName;
    private String phone;
    private LocalDateTime createdAt;

    public UserAdminDto() {}
    public UserAdminDto(Long id, String username, String fullName, String phone, LocalDateTime createdAt) {
        this.id = id; this.username = username; this.fullName = fullName; this.phone = phone; this.createdAt = createdAt;
    }
    // getters / setters
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; } public void setUsername(String username) { this.username = username; }
    public String getFullName() { return fullName; } public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; } public void setPhone(String phone) { this.phone = phone; }
    public LocalDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
