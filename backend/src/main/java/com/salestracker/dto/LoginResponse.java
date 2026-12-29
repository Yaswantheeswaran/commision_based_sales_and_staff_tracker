package com.salestracker.dto;

public class LoginResponse {
    private String token;
    private String role;
    private String fullName;
    private Long staffId;

    public LoginResponse(String token, String role, String fullName, Long staffId) {
        this.token = token;
        this.role = role;
        this.fullName = fullName;
        this.staffId = staffId;
    }

    public String getToken() {
        return token;
    }

    public String getRole() {
        return role;
    }

    public String getFullName() {
        return fullName;
    }

    public Long getStaffId() {
        return staffId;
    }
}
