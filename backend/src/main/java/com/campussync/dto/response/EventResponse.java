package com.campussync.dto.response;

import com.campussync.enums.EventStatus;
import com.campussync.enums.EventVisibility;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class EventResponse {
    private Long id;
    private String title;
    private String description;
    private String shortDescription;
    private Long departmentId;
    private String departmentName;
    private Long categoryId;
    private String categoryName;
    private String categoryColor;
    private Long organizerId;
    private String organizerName;
    private String venue;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime registrationDeadline;
    private Integer maxCapacity;
    private EventStatus status;
    private EventVisibility visibility;
    private String imageUrl;
    private Boolean isFeatured;
    private String tags;
    private Integer expectedAttendance;
    private Boolean foodRequired;
    private Integer seatingCapacity;
    private Double budgetAllocated;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    // Computed fields
    private long registeredCount;
    private long checkedInCount;
    private long availableSeats;
    private boolean isRegistered;
    private boolean hasAttended;
    private List<EligibilityRuleResponse> eligibilityRules;
}
