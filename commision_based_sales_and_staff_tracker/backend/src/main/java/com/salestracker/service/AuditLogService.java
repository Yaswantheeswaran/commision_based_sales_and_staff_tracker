package com.salestracker.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Records an audit trail entry for every sale, on a background thread
 * (see {@code AsyncConfig}) so logging never slows down the staff
 * member's "Add Sale" request. Uses a {@link ConcurrentLinkedQueue} -
 * a thread-safe collection - since multiple staff can log sales
 * concurrently.
 */
@Service
public class AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);
    private static final int MAX_ENTRIES = 500;

    private final Queue<String> recentEntries = new ConcurrentLinkedQueue<>();

    @Async("auditTaskExecutor")
    public void logSaleRecorded(Long saleId, Long staffId, String staffName, java.math.BigDecimal amount) {
        String entry = String.format("[%s] Sale #%d recorded for %s (staffId=%d) amount=%s on thread=%s",
                LocalDateTime.now(), saleId, staffName, staffId, amount, Thread.currentThread().getName());
        log.info(entry);
        recentEntries.add(entry);
        while (recentEntries.size() > MAX_ENTRIES) {
            recentEntries.poll();
        }
    }

    public List<String> getRecentEntries() {
        return List.copyOf(recentEntries);
    }
}
