package com.campussync.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class FeedbackSubmitRequest {
    @NotNull
    private Long eventId;
    @NotNull
    private Long formId;
    private List<FeedbackAnswerRequest> answers;

    @Data
    public static class FeedbackAnswerRequest {
        private Long questionId;
        private String textResponse;
        private Integer ratingResponse;
    }
}
