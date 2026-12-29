package com.salestracker.controller;

import com.salestracker.dto.CommissionResult;
import com.salestracker.dto.CommissionSlabRequest;
import com.salestracker.model.CommissionSlab;
import com.salestracker.security.AuthenticatedUser;
import com.salestracker.security.CurrentUserProvider;
import com.salestracker.service.CommissionService;
import com.salestracker.service.SaleService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/commission")
public class CommissionController {

    private final CommissionService commissionService;
    private final SaleService saleService;
    private final CurrentUserProvider currentUserProvider;

    public CommissionController(CommissionService commissionService, SaleService saleService,
                                 CurrentUserProvider currentUserProvider) {
        this.commissionService = commissionService;
        this.saleService = saleService;
        this.currentUserProvider = currentUserProvider;
    }

    /** Anyone authenticated can view the current slab configuration - it's public knowledge to staff. */
    @GetMapping("/slabs")
    public List<CommissionSlab> getSlabs() {
        return commissionService.getSlabs();
    }

    @PostMapping("/slabs")
    @PreAuthorize("hasRole('MANAGER')")
    public CommissionSlab saveSlab(@Valid @RequestBody CommissionSlabRequest request) {
        CommissionSlab slab = new CommissionSlab();
        slab.setSlabOrder(request.getSlabOrder());
        slab.setMinAmount(request.getMinAmount());
        slab.setMaxAmount(request.getMaxAmount());
        slab.setRatePercent(request.getRatePercent());
        return commissionService.addOrUpdateSlab(slab);
    }

    @DeleteMapping("/slabs/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public void deleteSlab(@PathVariable Long id) {
        commissionService.deleteSlab(id);
    }

    /**
     * Returns this month's commission breakdown for the current user (if
     * sales staff) - powers the "My Commission" screen. Managers must
     * pass staffId explicitly since they have no staffId of their own.
     */
    @GetMapping("/my-current-month")
    @PreAuthorize("hasRole('SALES_STAFF')")
    public CommissionResult getMyCurrentMonthCommission() {
        AuthenticatedUser user = currentUserProvider.getCurrentUser();
        YearMonth month = YearMonth.now();
        BigDecimal total = saleService.getSalesForStaffInMonth(user.getStaffId(), month).stream()
                .map(s -> s.getSaleAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return commissionService.calculate(total);
    }
}
