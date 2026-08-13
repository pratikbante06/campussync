package com.campussync.service.impl;

import com.campussync.dto.request.LoginRequest;
import com.campussync.dto.request.RegisterRequest;
import com.campussync.dto.response.AuthResponse;
import com.campussync.entity.Department;
import com.campussync.entity.User;
import com.campussync.exception.BusinessException;
import com.campussync.exception.ResourceNotFoundException;
import com.campussync.repository.DepartmentRepository;
import com.campussync.repository.UserRepository;
import com.campussync.security.JwtUtils;
import com.campussync.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email is already registered: " + request.getEmail());
        }

        Department department = null;
        if (request.getDepartmentId() != null) {
            department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", request.getDepartmentId()));
        }

        User user = User.builder()
            .name(request.getName())
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .role(request.getRole())
            .department(department)
            .rollNumber(request.getRollNumber())
            .yearOfStudy(request.getYearOfStudy())
            .branch(request.getBranch())
            .course(request.getCourse())
            .phoneNumber(request.getPhoneNumber())
            .build();

        userRepository.save(user);

        Authentication auth = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        String token = jwtUtils.generateToken(auth);
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();

        return AuthResponse.builder()
            .token(token)
            .type("Bearer")
            .id(userDetails.getId())
            .name(user.getName())
            .email(user.getEmail())
            .role(user.getRole())
            .departmentId(department != null ? department.getId() : null)
            .departmentName(department != null ? department.getName() : null)
            .build();
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(auth);
        String token = jwtUtils.generateToken(auth);
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();

        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!user.getIsActive()) {
            throw new BusinessException("Your account has been deactivated. Please contact admin.");
        }

        return AuthResponse.builder()
            .token(token)
            .type("Bearer")
            .id(userDetails.getId())
            .name(user.getName())
            .email(user.getEmail())
            .role(user.getRole())
            .departmentId(userDetails.getDepartmentId())
            .departmentName(user.getDepartment() != null ? user.getDepartment().getName() : null)
            .build();
    }

    public UserDetailsImpl getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (UserDetailsImpl) auth.getPrincipal();
    }
}
