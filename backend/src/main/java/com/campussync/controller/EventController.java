package com.campussync.controller;

import com.campussync.dto.request.EventRequest;
import com.campussync.dto.response.*;
import com.campussync.service.impl.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @GetMapping("/featured")
    public ResponseEntity<ApiResponse<List<EventResponse>>> getFeatured() {
        return ResponseEntity.ok(ApiResponse.success(eventService.getFeaturedEvents()));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<ApiResponse<List<EventResponse>>> getUpcoming(
            @RequestParam(defaultValue = "8") int limit) {
        return ResponseEntity.ok(ApiResponse.success(eventService.getUpcomingPublicEvents(limit)));
    }

    @GetMapping("/public")
    public ResponseEntity<ApiResponse<Page<EventResponse>>> getPublic(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size,
            @RequestParam(defaultValue = "startTime") String sortBy) {
        return ResponseEntity.ok(ApiResponse.success(eventService.getAllPublicEvents(page, size, sortBy)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<EventResponse>>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size) {
        return ResponseEntity.ok(ApiResponse.success(eventService.searchEvents(q, page, size)));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        return ResponseEntity.ok(ApiResponse.success(eventService.getPublicStats()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EventResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(eventService.getEventById(id)));
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FACULTY','DEPARTMENT_ADMIN')")
    public ResponseEntity<ApiResponse<Page<EventResponse>>> getAdminEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success(eventService.getAdminEvents(page, size)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FACULTY','DEPARTMENT_ADMIN')")
    public ResponseEntity<ApiResponse<EventResponse>> createEvent(@Valid @RequestBody EventRequest request) {
        EventResponse response = eventService.createEvent(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(response, "Event created successfully."));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FACULTY','DEPARTMENT_ADMIN')")
    public ResponseEntity<ApiResponse<EventResponse>> updateEvent(
            @PathVariable Long id, @Valid @RequestBody EventRequest request) {
        return ResponseEntity.ok(ApiResponse.success(eventService.updateEvent(id, request), "Event updated."));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FACULTY','DEPARTMENT_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteEvent(@PathVariable Long id) {
        eventService.deleteEvent(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Event cancelled successfully."));
    }
}
