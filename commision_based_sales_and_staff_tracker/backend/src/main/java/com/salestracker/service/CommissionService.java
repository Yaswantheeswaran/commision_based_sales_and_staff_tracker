package com.salestracker.service;

import com.salestracker.dto.CommissionResult;
import com.salestracker.model.CommissionSlab;
import com.salestracker.repository.CommissionSlabRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Core computation module (Section 9 of the brief). Applies a
 * PROGRESSIVE / tiered commission slab, the same way income-tax slabs
 * work: sales in the first tier are charged at the first rate, the
 * portion that falls in the next tier at the next rate, and so on.
 *
 * Default seeded slabs:
 *   ₹0      - ₹50,000   -> 3%
 *   ₹50,000 - ₹1,00,000  -> 5%
 *   above ₹1,00,000      -> 8%
 *
 * This is the single source of truth for commission math - the
 * frontend never re-implements this logic, it only displays what the
 * backend returns.
 */
@Service
public class CommissionService {

    private final CommissionSlabRepository slabRepository;

    public CommissionService(CommissionSlabRepository slabRepository) {
        this.slabRepository = slabRepository;
    }

    public List<CommissionSlab> getSlabs() {
        return slabRepository.findAllByOrderBySlabOrderAsc();
    }

    public CommissionSlab addOrUpdateSlab(CommissionSlab slab) {
        return slabRepository.save(slab);
    }

    public void deleteSlab(Long id) {
        slabRepository.deleteById(id);
    }

    /**
     * Runs the progressive slab calculation against a monthly sales total.
     * Uses an ArrayList to accumulate the slab-by-slab breakdown
     * (Collections Framework requirement).
     */
    public CommissionResult calculate(BigDecimal monthlySalesTotal) {
        List<CommissionSlab> slabs = getSlabs();
        List<CommissionResult.SlabBreakdown> breakdown = new ArrayList<>();

        BigDecimal remaining = monthlySalesTotal;
        BigDecimal totalCommission = BigDecimal.ZERO;
        BigDecimal previousMax = BigDecimal.ZERO;

        for (CommissionSlab slab : slabs) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            BigDecimal slabCeiling = slab.getMaxAmount(); // null = open-ended
            BigDecimal slabCapacity = (slabCeiling == null)
                    ? remaining
                    : slabCeiling.subtract(previousMax).max(BigDecimal.ZERO);

            BigDecimal amountInSlab = remaining.min(slabCapacity);
            if (amountInSlab.compareTo(BigDecimal.ZERO) <= 0) {
                previousMax = slabCeiling != null ? slabCeiling : previousMax;
                continue;
            }

            BigDecimal commissionForSlab = amountInSlab
                    .multiply(slab.getRatePercent())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            breakdown.add(new CommissionResult.SlabBreakdown(
                    slab.getSlabOrder(), amountInSlab, slab.getRatePercent(), commissionForSlab));

            totalCommission = totalCommission.add(commissionForSlab);
            remaining = remaining.subtract(amountInSlab);
            previousMax = slabCeiling != null ? slabCeiling : previousMax;
        }

        return new CommissionResult(monthlySalesTotal, totalCommission, breakdown);
    }
}
