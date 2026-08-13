package com.campussync.dto.response;

import lombok.*;
import java.util.List;
import java.util.Map;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AnalyticsResponse {
    private long totalEvents;
    private long totalStudents;
    private long totalRegistrations;
    private long totalAttendances;
    private double averageFillRate;
    private double averageAttendanceRate;
    private double averageRating;
    private List<Map<String, Object>> eventsByCategory;
    private List<Map<String, Object>> registrationsTrend;
    private List<Map<String, Object>> topEvents;
    private Map<String, Long> attendanceByDepartment;
}
