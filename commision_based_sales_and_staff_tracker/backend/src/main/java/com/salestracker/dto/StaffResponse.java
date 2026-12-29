package com.salestracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class StaffResponse {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private BigDecimal baseSalary;
    private LocalDate joinDate;
    private boolean active;

    public StaffResponse(Long id, String fullName, String email, String phone,
                          BigDecimal baseSalary, LocalDate joinDate, boolean active) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.baseSalary = baseSalary;
        this.joinDate = joinDate;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public BigDecimal getBaseSalary() {
        return baseSalary;
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }

    public boolean isActive() {
        return active;
    }
}
