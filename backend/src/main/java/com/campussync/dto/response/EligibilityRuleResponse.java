package com.campussync.dto.response;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class EligibilityRuleResponse {
    private Long id;
    private Long departmentId;
    private String departmentName;
    private Integer yearOfStudy;
    private String branch;
    private String course;
    private String customCriteria;
}
