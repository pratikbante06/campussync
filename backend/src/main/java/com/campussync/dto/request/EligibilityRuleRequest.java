package com.campussync.dto.request;

import lombok.Data;

@Data
public class EligibilityRuleRequest {
    private Long departmentId;
    private Integer yearOfStudy;
    private String branch;
    private String course;
    private String customCriteria;
}
