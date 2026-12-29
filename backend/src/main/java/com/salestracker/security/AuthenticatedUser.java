package com.salestracker.security;

/**
 * Lightweight representation of "who is calling right now", pulled off
 * the validated JWT by {@link JwtAuthFilter} and made available to
 * controllers/services via {@link CurrentUserProvider}.
 */
public class AuthenticatedUser {
    private final String username;
    private final String role;
    private final Long staffId;

    public AuthenticatedUser(String username, String role, Long staffId) {
        this.username = username;
        this.role = role;
        this.staffId = staffId;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public Long getStaffId() {
        return staffId;
    }

    public boolean isManager() {
        return "MANAGER".equals(role);
    }
}
