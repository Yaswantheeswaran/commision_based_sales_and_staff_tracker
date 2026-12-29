package com.salestracker.dto;

import java.math.BigDecimal;

public class ProductResponse {
    private Long id;
    private String name;
    private String category;
    private BigDecimal unitPrice;
    private boolean active;

    public ProductResponse(Long id, String name, String category, BigDecimal unitPrice, boolean active) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.unitPrice = unitPrice;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public boolean isActive() {
        return active;
    }
}
