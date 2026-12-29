package com.salestracker.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PayslipResponse {
    private Long staffId;
    private String staffName;
    private String email;
    private int payYear;
    private int payMonth;
    private BigDecimal totalSales;
    private BigDecimal baseSalary;
    private BigDecimal commissionAmount;
    private BigDecimal bonusAmount;
    private BigDecimal totalCompensation;
    private LocalDateTime generatedAt;

    public PayslipResponse(Long staffId, String staffName, String email, int payYear, int payMonth,
                            BigDecimal totalSales, BigDecimal baseSalary, BigDecimal commissionAmount,
                            BigDecimal bonusAmount, BigDecimal totalCompensation, LocalDateTime generatedAt) {
        this.staffId = staffId;
        this.staffName = staffName;
        this.email = email;
        this.payYear = payYear;
        this.payMonth = payMonth;
        this.totalSales = totalSales;
        this.baseSalary = baseSalary;
        this.commissionAmount = commissionAmount;
        this.bonusAmount = bonusAmount;
        this.totalCompensation = totalCompensation;
        this.generatedAt = generatedAt;
    }

    public Long getStaffId() {
        return staffId;
    }

    public String getStaffName() {
        return staffName;
    }

    public String getEmail() {
        return email;
    }

    public int getPayYear() {
        return payYear;
    }

    public int getPayMonth() {
        return payMonth;
    }

    public BigDecimal getTotalSales() {
        return totalSales;
    }

    public BigDecimal getBaseSalary() {
        return baseSalary;
    }

    public BigDecimal getCommissionAmount() {
        return commissionAmount;
    }

    public BigDecimal getBonusAmount() {
        return bonusAmount;
    }

    public BigDecimal getTotalCompensation() {
        return totalCompensation;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }
}
