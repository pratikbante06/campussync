package com.campussync.controller;

import com.campussync.dto.response.ApiResponse;
import com.campussync.entity.EventCategory;
import com.campussync.repository.EventCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final EventCategoryRepository categoryRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<EventCategory>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(categoryRepository.findAll()));
    }
}
