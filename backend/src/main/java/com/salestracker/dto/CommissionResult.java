package com.salestracker.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Result of running the tiered commission engine for one staff member's
 * monthly sales total. Deliberately exposes the slab-by-slab breakdown
 * so the calculation is transparent and auditable (fixes the "disputes
 * over commission tiers" problem called out in the project abstract).
 */
public class CommissionResult {

    public static class SlabBreakdown {
        private final int slabOrder;
        private final BigDecimal amountInSlab;
        private final BigDecimal ratePercent;
        private final BigDecimal commissionForSlab;

        public SlabBreakdown(int slabOrder, BigDecimal amountInSlab, BigDecimal ratePercent, BigDecimal commissionForSlab) {
            this.slabOrder = slabOrder;
            this.amountInSlab = amountInSlab;
            this.ratePercent = ratePercent;
            this.commissionForSlab = commissionForSlab;
        }

        public int getSlabOrder() {
            return slabOrder;
        }

        public BigDecimal getAmountInSlab() {
            return amountInSlab;
        }

        public BigDecimal getRatePercent() {
            return ratePercent;
        }

        public BigDecimal getCommissionForSlab() {
            return commissionForSlab;
        }
    }

    private final BigDecimal totalSales;
    private final BigDecimal totalCommission;
    private final List<SlabBreakdown> breakdown;

    public CommissionResult(BigDecimal totalSales, BigDecimal totalCommission, List<SlabBreakdown> breakdown) {
        this.totalSales = totalSales;
        this.totalCommission = totalCommission;
        this.breakdown = breakdown;
    }

    public BigDecimal getTotalSales() {
        return totalSales;
    }

    public BigDecimal getTotalCommission() {
        return totalCommission;
    }

    public List<SlabBreakdown> getBreakdown() {
        return breakdown;
    }
}
