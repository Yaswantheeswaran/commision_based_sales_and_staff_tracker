package com.salestracker.service;

import com.salestracker.dto.CommissionResult;
import com.salestracker.dto.LeaderboardEntry;
import com.salestracker.model.Sale;
import com.salestracker.model.Staff;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Builds the live performance leaderboard for a given month. Uses a
 * HashMap to aggregate per-staff totals from the raw transaction list,
 * and an ArrayList to hold the sorted, ranked result (Collections
 * Framework requirement).
 */
@Service
public class LeaderboardService {

    private final SaleService saleService;
    private final StaffService staffService;
    private final CommissionService commissionService;

    public LeaderboardService(SaleService saleService, StaffService staffService, CommissionService commissionService) {
        this.saleService = saleService;
        this.staffService = staffService;
        this.commissionService = commissionService;
    }

    public List<LeaderboardEntry> getLeaderboard(YearMonth month) {
        List<Sale> monthSales = saleService.getAllSalesInMonth(month);

        Map<Long, BigDecimal> totalsByStaff = new HashMap<>();
        Map<Long, Integer> countByStaff = new HashMap<>();

        for (Sale sale : monthSales) {
            totalsByStaff.merge(sale.getStaffId(), sale.getSaleAmount(), BigDecimal::add);
            countByStaff.merge(sale.getStaffId(), 1, Integer::sum);
        }

        List<LeaderboardEntry> unranked = new ArrayList<>();
        for (Map.Entry<Long, BigDecimal> entry : totalsByStaff.entrySet()) {
            Long staffId = entry.getKey();
            Staff staff = staffService.getStaffEntityOrThrow(staffId);
            CommissionResult commission = commissionService.calculate(entry.getValue());
            unranked.add(new LeaderboardEntry(0, staffId, staff.getFullName(), entry.getValue(),
                    commission.getTotalCommission(), countByStaff.getOrDefault(staffId, 0)));
        }

        unranked.sort(Comparator.comparing(LeaderboardEntry::getTotalSales).reversed());

        List<LeaderboardEntry> ranked = new ArrayList<>();
        int rank = 1;
        for (LeaderboardEntry entry : unranked) {
            ranked.add(new LeaderboardEntry(rank++, entry.getStaffId(), entry.getStaffName(),
                    entry.getTotalSales(), entry.getCommissionEarned(), entry.getTransactionCount()));
        }
        return ranked;
    }
}
