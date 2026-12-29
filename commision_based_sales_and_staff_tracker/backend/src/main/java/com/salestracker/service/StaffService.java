package com.salestracker.service;

import com.salestracker.dto.StaffRequest;
import com.salestracker.dto.StaffResponse;
import com.salestracker.exception.DuplicateRecordException;
import com.salestracker.exception.StaffNotFoundException;
import com.salestracker.model.Role;
import com.salestracker.model.Staff;
import com.salestracker.model.User;
import com.salestracker.repository.StaffRepository;
import com.salestracker.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class StaffService {

    private final StaffRepository staffRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public StaffService(StaffRepository staffRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.staffRepository = staffRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<StaffResponse> getAllStaff() {
        return staffRepository.findAll().stream().map(this::toResponse).toList();
    }

    public StaffResponse getStaffById(Long id) {
        Staff staff = staffRepository.findById(id).orElseThrow(() -> new StaffNotFoundException(id));
        return toResponse(staff);
    }

    @Transactional
    public StaffResponse createStaff(StaffRequest request) {
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new IllegalArgumentException("A login username is required for the new staff member.");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("A login password is required for the new staff member.");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateRecordException("Username '" + request.getUsername() + "' is already taken.");
        }

        Staff staff = new Staff(
                request.getFullName(),
                request.getEmail(),
                request.getPhone(),
                request.getBaseSalary(),
                request.getJoinDate() != null ? request.getJoinDate() : LocalDate.now()
        );
        staff = staffRepository.save(staff);

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.SALES_STAFF);
        user.setStaffId(staff.getId());
        user.setActive(true);
        userRepository.save(user);

        return toResponse(staff);
    }

    @Transactional
    public StaffResponse updateStaff(Long id, StaffRequest request) {
        Staff staff = staffRepository.findById(id).orElseThrow(() -> new StaffNotFoundException(id));
        staff.setFullName(request.getFullName());
        staff.setEmail(request.getEmail());
        staff.setPhone(request.getPhone());
        staff.setBaseSalary(request.getBaseSalary());
        if (request.getJoinDate() != null) {
            staff.setJoinDate(request.getJoinDate());
        }
        staff = staffRepository.save(staff);

        // Keep the linked login account's display details in sync.
        userRepository.findAll().stream()
                .filter(u -> id.equals(u.getStaffId()))
                .findFirst()
                .ifPresent(u -> {
                    u.setFullName(request.getFullName());
                    u.setEmail(request.getEmail());
                    u.setPhone(request.getPhone());
                    userRepository.save(u);
                });

        return toResponse(staff);
    }

    @Transactional
    public void deactivateStaff(Long id) {
        Staff staff = staffRepository.findById(id).orElseThrow(() -> new StaffNotFoundException(id));
        staff.setActive(false);
        staffRepository.save(staff);

        userRepository.findAll().stream()
                .filter(u -> id.equals(u.getStaffId()))
                .findFirst()
                .ifPresent(u -> {
                    u.setActive(false);
                    userRepository.save(u);
                });
    }

    public Staff getStaffEntityOrThrow(Long id) {
        return staffRepository.findById(id).orElseThrow(() -> new StaffNotFoundException(id));
    }

    private StaffResponse toResponse(Staff staff) {
        return new StaffResponse(staff.getId(), staff.getFullName(), staff.getEmail(), staff.getPhone(),
                staff.getBaseSalary(), staff.getJoinDate(), staff.isActive());
    }
}
