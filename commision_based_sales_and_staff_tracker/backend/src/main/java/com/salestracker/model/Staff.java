package com.salestracker.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A sales staff member's HR profile: base salary and employment status,
 * on top of the personal details inherited from {@link Person}.
 */
@Entity
@Table(name = "staff")
public class Staff extends Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "base_salary", nullable = false, precision = 12, scale = 2)
    private BigDecimal baseSalary;

    @Column(name = "join_date", nullable = false)
    private LocalDate joinDate;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    public Staff() {
        super();
    }

    public Staff(String fullName, String email, String phone, BigDecimal baseSalary, LocalDate joinDate) {
        super(fullName, email, phone);
        this.baseSalary = baseSalary;
        this.joinDate = joinDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getBaseSalary() {
        return baseSalary;
    }

    public void setBaseSalary(BigDecimal baseSalary) {
        this.baseSalary = baseSalary;
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }

    public void setJoinDate(LocalDate joinDate) {
        this.joinDate = joinDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
