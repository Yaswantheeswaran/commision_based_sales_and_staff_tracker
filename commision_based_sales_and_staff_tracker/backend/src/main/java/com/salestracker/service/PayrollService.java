package com.salestracker.service;

import com.salestracker.dto.CommissionResult;
import com.salestracker.dto.PayslipResponse;
import com.salestracker.model.MonthlyPayroll;
import com.salestracker.model.Sale;
import com.salestracker.model.Staff;
import com.salestracker.repository.MonthlyPayrollRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

/**
 * Generates the monthly compensation summary for one or all staff:
 * base salary + tiered commission + performance bonus = total
 * compensation. A bonus of 2% of monthly sales is applied once a staff
 * member's sales exceed the top slab threshold (>1,00,000), rewarding
 * top performers - this is the only "bonus" logic in the system and it
 * is fully transparent in the payslip breakdown.
 */
@Service
public class PayrollService {

    private static final BigDecimal BONUS_THRESHOLD = new BigDecimal("100000");
    private static final BigDecimal BONUS_RATE = new BigDecimal("0.02");

    private final SaleService saleService;
    private final StaffService staffService;
    private final CommissionService commissionService;
    private final MonthlyPayrollRepository payrollRepository;

    public PayrollService(SaleService saleService, StaffService staffService,
                           CommissionService commissionService, MonthlyPayrollRepository payrollRepository) {
        this.saleService = saleService;
        this.staffService = staffService;
        this.commissionService = commissionService;
        this.payrollRepository = payrollRepository;
    }

    public PayslipResponse generatePayslip(Long staffId, YearMonth month) {
        Staff staff = staffService.getStaffEntityOrThrow(staffId);
        List<Sale> sales = saleService.getSalesForStaffInMonth(staffId, month);

        BigDecimal totalSales = sales.stream()
                .map(Sale::getSaleAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        CommissionResult commissionResult = commissionService.calculate(totalSales);
        BigDecimal commission = commissionResult.getTotalCommission();

        BigDecimal bonus = totalSales.compareTo(BONUS_THRESHOLD) > 0
                ? totalSales.multiply(BONUS_RATE).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal totalCompensation = staff.getBaseSalary().add(commission).add(bonus);

        MonthlyPayroll payroll = payrollRepository
                .findByStaffIdAndPayYearAndPayMonth(staffId, month.getYear(), month.getMonthValue())
                .orElseGet(MonthlyPayroll::new);

        payroll.setStaffId(staffId);
        payroll.setPayYear(month.getYear());
        payroll.setPayMonth(month.getMonthValue());
        payroll.setTotalSales(totalSales);
        payroll.setCommissionAmount(commission);
        payroll.setBaseSalary(staff.getBaseSalary());
        payroll.setBonusAmount(bonus);
        payroll.setTotalCompensation(totalCompensation);
        payroll.setGeneratedAt(LocalDateTime.now());
        payroll = payrollRepository.save(payroll);

        return toResponse(payroll, staff);
    }

    public List<PayslipResponse> generatePayrollForAllStaff(YearMonth month) {
        return staffService.getAllStaff().stream()
                .map(s -> generatePayslip(s.getId(), month))
                .toList();
    }

    public List<PayslipResponse> getPayrollHistory(Long staffId) {
        Staff staff = staffService.getStaffEntityOrThrow(staffId);
        return payrollRepository.findByStaffIdOrderByPayYearDescPayMonthDesc(staffId).stream()
                .map(p -> toResponse(p, staff))
                .toList();
    }

    private PayslipResponse toResponse(MonthlyPayroll payroll, Staff staff) {
        return new PayslipResponse(staff.getId(), staff.getFullName(), staff.getEmail(),
                payroll.getPayYear(), payroll.getPayMonth(), payroll.getTotalSales(), payroll.getBaseSalary(),
                payroll.getCommissionAmount(), payroll.getBonusAmount(), payroll.getTotalCompensation(),
                payroll.getGeneratedAt());
    }
}
