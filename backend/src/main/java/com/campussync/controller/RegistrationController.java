package com.campussync.controller;

import com.campussync.dto.response.*;
import com.campussync.service.impl.RegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/registrations")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegistrationService registrationService;

    @PostMapping("/events/{eventId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<RegistrationResponse>> register(@PathVariable Long eventId) {
        return ResponseEntity.ok(ApiResponse.success(
            registrationService.registerForEvent(eventId), "Successfully registered for the event."));
    }

    @DeleteMapping("/events/{eventId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> cancel(@PathVariable Long eventId) {
        registrationService.cancelRegistration(eventId);
        return ResponseEntity.ok(ApiResponse.success(null, "Registration cancelled."));
    }

    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<RegistrationResponse>>> myRegistrations() {
        return ResponseEntity.ok(ApiResponse.success(registrationService.getMyRegistrations()));
    }

    @GetMapping("/events/{eventId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FACULTY','DEPARTMENT_ADMIN')")
    public ResponseEntity<ApiResponse<List<RegistrationResponse>>> eventRegistrations(@PathVariable Long eventId) {
        return ResponseEntity.ok(ApiResponse.success(registrationService.getEventRegistrations(eventId)));
    }
}
