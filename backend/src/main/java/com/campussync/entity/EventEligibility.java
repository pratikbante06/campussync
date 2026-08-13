package com.campussync.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "event_eligibility")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventEligibility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Event event;

    // null means any department is eligible
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Department department;

    // null means any year
    @Column(name = "year_of_study")
    private Integer yearOfStudy;

    // null means any branch
    @Column(length = 100)
    private String branch;

    // null means any course
    @Column(length = 100)
    private String course;

    // Optional custom note
    @Column(name = "custom_criteria", length = 500)
    private String customCriteria;
}
