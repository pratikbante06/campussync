package com.campussync.controller;

import com.campussync.dto.response.*;
import com.campussync.service.impl.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping("/check-in")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FACULTY','DEPARTMENT_ADMIN')")
    public ResponseEntity<ApiResponse<AttendanceResponse>> checkIn(@RequestBody Map<String, String> body) {
        String qrContent = body.get("qrContent");
        return ResponseEntity.ok(ApiResponse.success(
            attendanceService.checkInByQr(qrContent), "Check-in successful."));
    }

    @PostMapping("/check-out")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FACULTY','DEPARTMENT_ADMIN')")
    public ResponseEntity<ApiResponse<AttendanceResponse>> checkOut(@RequestBody Map<String, Long> body) {
        return ResponseEntity.ok(ApiResponse.success(
            attendanceService.checkOut(body.get("userId"), body.get("eventId")), "Check-out successful."));
    }

    @GetMapping("/events/{eventId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FACULTY','DEPARTMENT_ADMIN')")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getEventAttendance(@PathVariable Long eventId) {
        return ResponseEntity.ok(ApiResponse.success(attendanceService.getEventAttendance(eventId)));
    }

    @PostMapping("/events/{eventId}/process-absentees")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FACULTY')")
    public ResponseEntity<ApiResponse<Void>> processAbsentees(@PathVariable Long eventId) {
        attendanceService.processAbsentees(eventId);
        return ResponseEntity.ok(ApiResponse.success(null, "Absentees processed and reliability scores updated."));
    }
}
