package com.campussync.controller;

import com.campussync.dto.response.*;
import com.campussync.service.impl.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/overview")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FACULTY','DEPARTMENT_ADMIN')")
    public ResponseEntity<ApiResponse<AnalyticsResponse>> getOverview() {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getOverviewAnalytics()));
    }

    @GetMapping("/events/{eventId}/resource-plan")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FACULTY','DEPARTMENT_ADMIN')")
    public ResponseEntity<ApiResponse<java.util.Map<String, Object>>> getResourcePlan(
            @PathVariable Long eventId) {
        return ResponseEntity.ok(ApiResponse.success(analyticsService.getResourcePlan(eventId)));
    }
}
