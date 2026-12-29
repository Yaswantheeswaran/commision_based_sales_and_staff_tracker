package com.salestracker.model;

import jakarta.persistence.*;

/**
 * A login account. Extends {@link Person} to inherit the common
 * personal-details fields (Inheritance requirement). Every account has
 * exactly one {@link Role}; a SALES_STAFF account is linked 1:1 to a
 * {@link Staff} profile via {@code staffId}.
 */
@Entity
@Table(name = "users")
public class User extends Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false, unique = true, length = 60)
    private String username;

    /** BCrypt password hash - the raw password is never stored or returned. */
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private Role role;

    /** Null for MANAGER accounts; references staff.id for SALES_STAFF accounts. */
    @Column(name = "staff_id")
    private Long staffId;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    public User() {
        super();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Long getStaffId() {
        return staffId;
    }

    public void setStaffId(Long staffId) {
        this.staffId = staffId;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
