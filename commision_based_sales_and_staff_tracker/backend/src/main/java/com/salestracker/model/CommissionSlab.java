package com.salestracker.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * One tier of the progressive commission slab table, e.g.
 * "0 - 50,000 @ 3%". {@code maxAmount} is nullable to represent an
 * open-ended top tier ("above X"). Manager-editable via
 * CommissionController so the rates in the CGB1201 brief are
 * configuration, not hard-coded magic numbers.
 */
@Entity
@Table(name = "commission_slabs")
public class CommissionSlab {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "slab_order", nullable = false)
    private Integer slabOrder;

    @Column(name = "min_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal minAmount;

    /** Null = no upper bound (the final, open-ended tier). */
    @Column(name = "max_amount", precision = 12, scale = 2)
    private BigDecimal maxAmount;

    @Column(name = "rate_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal ratePercent;

    public CommissionSlab() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getSlabOrder() {
        return slabOrder;
    }

    public void setSlabOrder(Integer slabOrder) {
        this.slabOrder = slabOrder;
    }

    public BigDecimal getMinAmount() {
        return minAmount;
    }

    public void setMinAmount(BigDecimal minAmount) {
        this.minAmount = minAmount;
    }

    public BigDecimal getMaxAmount() {
        return maxAmount;
    }

    public void setMaxAmount(BigDecimal maxAmount) {
        this.maxAmount = maxAmount;
    }

    public BigDecimal getRatePercent() {
        return ratePercent;
    }

    public void setRatePercent(BigDecimal ratePercent) {
        this.ratePercent = ratePercent;
    }
}
