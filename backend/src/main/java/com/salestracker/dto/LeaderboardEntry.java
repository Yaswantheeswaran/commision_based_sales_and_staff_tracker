package com.salestracker.dto;

import java.math.BigDecimal;

public class LeaderboardEntry {
    private int rank;
    private Long staffId;
    private String staffName;
    private BigDecimal totalSales;
    private BigDecimal commissionEarned;
    private int transactionCount;

    public LeaderboardEntry(int rank, Long staffId, String staffName, BigDecimal totalSales,
                             BigDecimal commissionEarned, int transactionCount) {
        this.rank = rank;
        this.staffId = staffId;
        this.staffName = staffName;
        this.totalSales = totalSales;
        this.commissionEarned = commissionEarned;
        this.transactionCount = transactionCount;
    }

    public int getRank() {
        return rank;
    }

    public Long getStaffId() {
        return staffId;
    }

    public String getStaffName() {
        return staffName;
    }

    public BigDecimal getTotalSales() {
        return totalSales;
    }

    public BigDecimal getCommissionEarned() {
        return commissionEarned;
    }

    public int getTransactionCount() {
        return transactionCount;
    }
}
