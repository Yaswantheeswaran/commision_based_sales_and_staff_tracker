package com.salestracker.repository;

import com.salestracker.model.CommissionSlab;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CommissionSlabRepository extends JpaRepository<CommissionSlab, Long> {
    List<CommissionSlab> findAllByOrderBySlabOrderAsc();
}
