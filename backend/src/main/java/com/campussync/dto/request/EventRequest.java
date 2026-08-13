package com.campussync.dto.request;

import com.campussync.enums.EventStatus;
import com.campussync.enums.EventVisibility;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class EventRequest {
    @NotBlank @Size(max = 200)
    private String title;

    @NotBlank
    private String description;

    private String shortDescription;
    private Long departmentId;
    private Long categoryId;

    @NotBlank
    private String venue;

    @NotNull
    private LocalDateTime startTime;

    @NotNull
    private LocalDateTime endTime;

    private LocalDateTime registrationDeadline;

    @Min(1)
    private Integer maxCapacity;

    private EventStatus status = EventStatus.PUBLISHED;
    private EventVisibility visibility = EventVisibility.PUBLIC;
    private String imageUrl;
    private Boolean isFeatured = false;
    private String tags;
    private Integer expectedAttendance;
    private Boolean foodRequired = false;
    private Integer seatingCapacity;
    private Double budgetAllocated;
    private List<EligibilityRuleRequest> eligibilityRules;
}
