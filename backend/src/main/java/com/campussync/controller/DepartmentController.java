package com.campussync.controller;

import com.campussync.dto.response.*;
import com.campussync.entity.Department;
import com.campussync.exception.BusinessException;
import com.campussync.exception.ResourceNotFoundException;
import com.campussync.repository.DepartmentRepository;
import com.campussync.repository.EventRepository;
import com.campussync.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<DepartmentResponse>>> getAll() {
        List<DepartmentResponse> list = departmentRepository.findAll().stream()
            .map(d -> DepartmentResponse.builder()
                .id(d.getId()).name(d.getName()).code(d.getCode())
                .description(d.getDescription()).headName(d.getHeadName())
                .studentCount(userRepository.findStudentsByDepartment(d.getId()).size())
                .eventCount(eventRepository.findByDepartmentId(d.getId()).size())
                .build())
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DepartmentResponse>> getById(@PathVariable Long id) {
        Department d = departmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Department", id));
        return ResponseEntity.ok(ApiResponse.success(DepartmentResponse.builder()
            .id(d.getId()).name(d.getName()).code(d.getCode())
            .description(d.getDescription()).headName(d.getHeadName())
            .studentCount(userRepository.findStudentsByDepartment(d.getId()).size())
            .eventCount(eventRepository.findByDepartmentId(d.getId()).size())
            .build()));
    }
}
