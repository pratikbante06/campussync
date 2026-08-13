package com.campussync.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "feedback_questions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeedbackQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "form_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private FeedbackForm form;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String questionText;

    // TEXT, RATING, MULTIPLE_CHOICE, YES_NO
    @Column(name = "question_type", length = 30, nullable = false)
    private String questionType;

    @Column(name = "is_required")
    @Builder.Default
    private Boolean isRequired = true;

    @Column(name = "sort_order")
    @Builder.Default
    private Integer sortOrder = 0;

    // For multiple choice options (stored as comma-separated)
    @Column(name = "options", length = 1000)
    private String options;

    @OneToMany(mappedBy = "question", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<FeedbackResponse> responses;
}
