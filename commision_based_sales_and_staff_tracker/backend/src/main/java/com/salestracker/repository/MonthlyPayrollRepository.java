package com.salestracker.repository;

import com.salestracker.model.MonthlyPayroll;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MonthlyPayrollRepository extends JpaRepository<MonthlyPayroll, Long> {
    Optional<MonthlyPayroll> findByStaffIdAndPayYearAndPayMonth(Long staffId, Integer payYear, Integer payMonth);
    List<MonthlyPayroll> findByPayYearAndPayMonth(Integer payYear, Integer payMonth);
    List<MonthlyPayroll> findByStaffIdOrderByPayYearDescPayMonthDesc(Long staffId);
}
