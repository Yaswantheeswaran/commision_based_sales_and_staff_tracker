package com.salestracker.repository;

import com.salestracker.model.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    List<Sale> findByStaffIdOrderBySaleTimestampDesc(Long staffId);

    List<Sale> findAllByOrderBySaleTimestampDesc();

    @Query("select s from Sale s where s.staffId = :staffId and s.saleTimestamp >= :start and s.saleTimestamp < :end")
    List<Sale> findByStaffAndMonth(@Param("staffId") Long staffId,
                                    @Param("start") LocalDateTime start,
                                    @Param("end") LocalDateTime end);

    @Query("select s from Sale s where s.saleTimestamp >= :start and s.saleTimestamp < :end")
    List<Sale> findAllInMonth(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
