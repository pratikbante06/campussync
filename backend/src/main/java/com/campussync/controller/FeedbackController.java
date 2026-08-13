package com.campussync.controller;

import com.campussync.dto.request.FeedbackSubmitRequest;
import com.campussync.dto.response.*;
import com.campussync.service.impl.FeedbackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    @GetMapping("/events/{eventId}/form")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getForm(@PathVariable Long eventId) {
        return ResponseEntity.ok(ApiResponse.success(feedbackService.getActiveFeedbackForm(eventId)));
    }

    @PostMapping("/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<Void>> submit(@Valid @RequestBody FeedbackSubmitRequest request) {
        feedbackService.submitFeedback(request);
        return ResponseEntity.ok(ApiResponse.success(null, "Feedback submitted successfully. Thank you!"));
    }

    @GetMapping("/events/{eventId}/analytics")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FACULTY','DEPARTMENT_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> analytics(@PathVariable Long eventId) {
        return ResponseEntity.ok(ApiResponse.success(feedbackService.getFeedbackAnalytics(eventId)));
    }
}
