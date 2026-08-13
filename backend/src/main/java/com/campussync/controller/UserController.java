package com.campussync.controller;

import com.campussync.dto.response.*;
import com.campussync.entity.User;
import com.campussync.exception.ResourceNotFoundException;
import com.campussync.repository.UserRepository;
import com.campussync.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserResponse>> getMe(@AuthenticationPrincipal UserDetailsImpl current) {
        User user = userRepository.findById(current.getId())
            .orElseThrow(() -> new ResourceNotFoundException("User", current.getId()));
        return ResponseEntity.ok(ApiResponse.success(toResponse(user)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FACULTY')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success(
            userRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList())));
    }

    @GetMapping("/department/{deptId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FACULTY','DEPARTMENT_ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getDeptUsers(@PathVariable Long deptId) {
        return ResponseEntity.ok(ApiResponse.success(
            userRepository.findByDepartmentId(deptId).stream().map(this::toResponse).collect(Collectors.toList())));
    }

    @PatchMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FACULTY')")
    public ResponseEntity<ApiResponse<Void>> deactivate(@PathVariable Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User", id));
        user.setIsActive(false);
        userRepository.save(user);
        return ResponseEntity.ok(ApiResponse.success(null, "User deactivated."));
    }

    private UserResponse toResponse(User u) {
        return UserResponse.builder()
            .id(u.getId()).name(u.getName()).email(u.getEmail()).role(u.getRole())
            .departmentId(u.getDepartment() != null ? u.getDepartment().getId() : null)
            .departmentName(u.getDepartment() != null ? u.getDepartment().getName() : null)
            .rollNumber(u.getRollNumber()).yearOfStudy(u.getYearOfStudy())
            .branch(u.getBranch()).course(u.getCourse()).phoneNumber(u.getPhoneNumber())
            .reliabilityScore(u.getReliabilityScore()).isActive(u.getIsActive())
            .createdAt(u.getCreatedAt()).build();
    }
}
