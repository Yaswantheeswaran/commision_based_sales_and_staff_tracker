package com.salestracker.controller;

import com.salestracker.dto.SaleRequest;
import com.salestracker.dto.SaleResponse;
import com.salestracker.security.CurrentUserProvider;
import com.salestracker.service.SaleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sales")
public class SaleController {

    private final SaleService saleService;
    private final CurrentUserProvider currentUserProvider;

    public SaleController(SaleService saleService, CurrentUserProvider currentUserProvider) {
        this.saleService = saleService;
        this.currentUserProvider = currentUserProvider;
    }

    /** Sales staff only: log a transaction for themselves. */
    @PostMapping
    @PreAuthorize("hasRole('SALES_STAFF')")
    @ResponseStatus(HttpStatus.CREATED)
    public SaleResponse logSale(@Valid @RequestBody SaleRequest request) {
        return saleService.logSale(currentUserProvider.getCurrentUser(), request);
    }

    /** Manager only: every transaction across the whole store. */
    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public List<SaleResponse> getAllSales() {
        return saleService.getAllSales();
    }

    /** Sales staff only: their own transaction history. */
    @GetMapping("/mine")
    @PreAuthorize("hasRole('SALES_STAFF')")
    public List<SaleResponse> getMySales() {
        return saleService.getMySales(currentUserProvider.getCurrentUser());
    }
}
