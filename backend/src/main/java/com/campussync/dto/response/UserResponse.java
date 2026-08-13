package com.campussync.dto.response;

import com.campussync.enums.Role;
import lombok.*;

import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private Role role;
    private Long departmentId;
    private String departmentName;
    private String rollNumber;
    private Integer yearOfStudy;
    private String branch;
    private String course;
    private String phoneNumber;
    private Double reliabilityScore;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
