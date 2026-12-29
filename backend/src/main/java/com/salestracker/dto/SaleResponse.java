package com.salestracker.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SaleResponse {
    private Long id;
    private Long staffId;
    private String staffName;
    private Long productId;
    private String productName;
    private Integer quantity;
    private BigDecimal saleAmount;
    private LocalDateTime saleTimestamp;
    private String notes;

    public SaleResponse(Long id, Long staffId, String staffName, Long productId, String productName,
                         Integer quantity, BigDecimal saleAmount, LocalDateTime saleTimestamp, String notes) {
        this.id = id;
        this.staffId = staffId;
        this.staffName = staffName;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.saleAmount = saleAmount;
        this.saleTimestamp = saleTimestamp;
        this.notes = notes;
    }

    public Long getId() {
        return id;
    }

    public Long getStaffId() {
        return staffId;
    }

    public String getStaffName() {
        return staffName;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getSaleAmount() {
        return saleAmount;
    }

    public LocalDateTime getSaleTimestamp() {
        return saleTimestamp;
    }

    public String getNotes() {
        return notes;
    }
}
