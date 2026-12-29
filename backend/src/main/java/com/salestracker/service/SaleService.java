package com.salestracker.service;

import com.salestracker.dto.SaleRequest;
import com.salestracker.dto.SaleResponse;
import com.salestracker.exception.InvalidSalesAmountException;
import com.salestracker.exception.UnauthorizedActionException;
import com.salestracker.model.Product;
import com.salestracker.model.Sale;
import com.salestracker.model.Staff;
import com.salestracker.repository.SaleRepository;
import com.salestracker.security.AuthenticatedUser;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Service
public class SaleService {

    private static final BigDecimal MAX_SANE_SALE_AMOUNT = new BigDecimal("10000000"); // 1 crore sanity ceiling

    private final SaleRepository saleRepository;
    private final StaffService staffService;
    private final ProductService productService;
    private final AuditLogService auditLogService;

    public SaleService(SaleRepository saleRepository, StaffService staffService,
                        ProductService productService, AuditLogService auditLogService) {
        this.saleRepository = saleRepository;
        this.staffService = staffService;
        this.productService = productService;
        this.auditLogService = auditLogService;
    }

    /**
     * Logs a sale for the CURRENTLY AUTHENTICATED staff member. Staff ID
     * is never taken from the request body - only from the JWT - so a
     * sales staff member can never log a transaction under someone
     * else's name.
     */
    public SaleResponse logSale(AuthenticatedUser currentUser, SaleRequest request) {
        if (currentUser.getStaffId() == null) {
            throw new UnauthorizedActionException("Only sales staff accounts can log sales.");
        }

        Staff staff = staffService.getStaffEntityOrThrow(currentUser.getStaffId());
        Product product = productService.getProductEntityOrThrow(request.getProductId());

        BigDecimal amount = request.getSaleAmount() != null
                ? request.getSaleAmount()
                : product.getUnitPrice().multiply(BigDecimal.valueOf(request.getQuantity()));

        validateAmount(amount);

        Sale sale = new Sale();
        sale.setStaffId(staff.getId());
        sale.setProductId(product.getId());
        sale.setQuantity(request.getQuantity());
        sale.setSaleAmount(amount);
        sale.setSaleTimestamp(LocalDateTime.now());
        sale.setNotes(request.getNotes());

        sale = saleRepository.save(sale);
        auditLogService.logSaleRecorded(sale.getId(), staff.getId(), staff.getFullName(), amount);

        return toResponse(sale, staff, product);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidSalesAmountException("Sale amount must be greater than zero.");
        }
        if (amount.compareTo(MAX_SANE_SALE_AMOUNT) > 0) {
            throw new InvalidSalesAmountException("Sale amount looks unrealistic. Please verify and re-enter.");
        }
    }

    /** Manager view: every transaction across all staff. */
    public List<SaleResponse> getAllSales() {
        return saleRepository.findAllByOrderBySaleTimestampDesc().stream()
                .map(this::enrichAndConvert)
                .toList();
    }

    /** Staff view: only the authenticated staff member's own transactions. */
    public List<SaleResponse> getMySales(AuthenticatedUser currentUser) {
        if (currentUser.getStaffId() == null) {
            throw new UnauthorizedActionException("Only sales staff accounts have a personal sales history.");
        }
        return saleRepository.findByStaffIdOrderBySaleTimestampDesc(currentUser.getStaffId()).stream()
                .map(this::enrichAndConvert)
                .toList();
    }

    public List<Sale> getSalesForStaffInMonth(Long staffId, YearMonth month) {
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();
        return saleRepository.findByStaffAndMonth(staffId, start, end);
    }

    public List<Sale> getAllSalesInMonth(YearMonth month) {
        LocalDateTime start = month.atDay(1).atStartOfDay();
        LocalDateTime end = month.plusMonths(1).atDay(1).atStartOfDay();
        return saleRepository.findAllInMonth(start, end);
    }

    private SaleResponse enrichAndConvert(Sale sale) {
        Staff staff = staffService.getStaffEntityOrThrow(sale.getStaffId());
        Product product = productService.getProductEntityOrThrow(sale.getProductId());
        return toResponse(sale, staff, product);
    }

    private SaleResponse toResponse(Sale sale, Staff staff, Product product) {
        return new SaleResponse(sale.getId(), staff.getId(), staff.getFullName(), product.getId(),
                product.getName(), sale.getQuantity(), sale.getSaleAmount(), sale.getSaleTimestamp(), sale.getNotes());
    }
}
