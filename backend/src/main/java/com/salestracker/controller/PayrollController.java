package com.salestracker.controller;

import com.salestracker.dto.PayslipResponse;
import com.salestracker.service.PayrollService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/payroll")
@PreAuthorize("hasRole('MANAGER')")
public class PayrollController {

    private final PayrollService payrollService;

    public PayrollController(PayrollService payrollService) {
        this.payrollService = payrollService;
    }

    /** Generate/refresh payroll for every active staff member for the given month (defaults to current month). */
    @PostMapping("/generate")
    public List<PayslipResponse> generatePayroll(@RequestParam(required = false) String month) {
        YearMonth ym = (month != null && !month.isBlank()) ? YearMonth.parse(month) : YearMonth.now();
        return payrollService.generatePayrollForAllStaff(ym);
    }

    /** Generate/refresh a single staff member's payslip for the given month. */
    @PostMapping("/generate/{staffId}")
    public PayslipResponse generateForStaff(@PathVariable Long staffId, @RequestParam(required = false) String month) {
        YearMonth ym = (month != null && !month.isBlank()) ? YearMonth.parse(month) : YearMonth.now();
        return payrollService.generatePayslip(staffId, ym);
    }

    /** Full payslip history for one staff member. */
    @GetMapping("/{staffId}")
    public List<PayslipResponse> getHistory(@PathVariable Long staffId) {
        return payrollService.getPayrollHistory(staffId);
    }
}
