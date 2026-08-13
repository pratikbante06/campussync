package com.campussync.service.impl;

import com.campussync.dto.request.FeedbackSubmitRequest;
import com.campussync.entity.*;
import com.campussync.enums.NotificationType;
import com.campussync.exception.*;
import com.campussync.repository.*;
import com.campussync.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final FeedbackFormRepository formRepository;
    private final FeedbackQuestionRepository questionRepository;
    private final FeedbackResponseRepository responseRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final AttendanceRepository attendanceRepository;
    private final NotificationService notificationService;

    @Transactional
    public void submitFeedback(FeedbackSubmitRequest request) {
        UserDetailsImpl current = getCurrentUser();
        User user = userRepository.findById(current.getId())
            .orElseThrow(() -> new ResourceNotFoundException("User", current.getId()));
        Event event = eventRepository.findById(request.getEventId())
            .orElseThrow(() -> new ResourceNotFoundException("Event", request.getEventId()));

        if (!attendanceRepository.existsByUserIdAndEventId(current.getId(), request.getEventId())) {
            throw new BusinessException("You must have attended the event to submit feedback.");
        }

        List<FeedbackResponse> existing = responseRepository.findByEventIdAndUserId(
            request.getEventId(), current.getId());
        if (!existing.isEmpty()) {
            throw new BusinessException("You have already submitted feedback for this event.");
        }

        formRepository.findById(request.getFormId())
            .orElseThrow(() -> new ResourceNotFoundException("Feedback form", request.getFormId()));

        if (request.getAnswers() != null) {
            for (FeedbackSubmitRequest.FeedbackAnswerRequest answer : request.getAnswers()) {
                FeedbackQuestion question = questionRepository.findById(answer.getQuestionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Question", answer.getQuestionId()));

                if (question.getIsRequired() &&
                    answer.getTextResponse() == null && answer.getRatingResponse() == null) {
                    throw new BusinessException("Question '" + question.getQuestionText() + "' is required.");
                }

                FeedbackResponse resp = FeedbackResponse.builder()
                    .question(question).user(user).event(event)
                    .textResponse(answer.getTextResponse())
                    .ratingResponse(answer.getRatingResponse()).build();
                responseRepository.save(resp);
            }
        }
    }

    /**
     * Returns the active feedback form for an event as a Map
     * suitable for the REST response. Returns an empty map if no form exists.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getActiveFeedbackForm(Long eventId) {
        Optional<FeedbackForm> formOpt = formRepository.findByEventIdAndIsActive(eventId, true);
        if (formOpt.isEmpty()) {
            return Collections.emptyMap();
        }
        FeedbackForm form = formOpt.get();
        List<FeedbackQuestion> questions = questionRepository.findByFormIdOrderBySortOrderAsc(form.getId());

        List<Map<String, Object>> questionList = new ArrayList<>();
        for (FeedbackQuestion q : questions) {
            Map<String, Object> qMap = new LinkedHashMap<>();
            qMap.put("id", q.getId());
            qMap.put("questionText", q.getQuestionText());
            qMap.put("questionType", q.getQuestionType());
            qMap.put("isRequired", q.getIsRequired());
            qMap.put("sortOrder", q.getSortOrder());
            if (q.getOptions() != null) {
                qMap.put("options", Arrays.asList(q.getOptions().split(",")));
            }
            questionList.add(qMap);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("formId", form.getId());
        result.put("title", form.getTitle());
        result.put("description", form.getDescription());
        result.put("eventId", eventId);
        result.put("questions", questionList);
        return result;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getFeedbackAnalytics(Long eventId) {
        Map<String, Object> analytics = new LinkedHashMap<>();
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new ResourceNotFoundException("Event", eventId));

        double avgRating = Optional.ofNullable(
            responseRepository.findAverageRatingByEventId(eventId)).orElse(0.0);
        long respondents = responseRepository.countDistinctRespondentsByEventId(eventId);
        long attended = attendanceRepository.countCheckedInByEventId(eventId);
        double responseRate = attended > 0 ? (respondents * 100.0 / attended) : 0;

        analytics.put("eventId", eventId);
        analytics.put("eventTitle", event.getTitle());
        analytics.put("averageRating", Math.round(avgRating * 10.0) / 10.0);
        analytics.put("totalRespondents", respondents);
        analytics.put("totalAttended", attended);
        analytics.put("responseRate", Math.round(responseRate * 10.0) / 10.0);

        List<FeedbackForm> forms = formRepository.findByEventId(eventId);
        List<Map<String, Object>> questionStats = new ArrayList<>();
        for (FeedbackForm form : forms) {
            List<FeedbackQuestion> questions = questionRepository.findByFormIdOrderBySortOrderAsc(form.getId());
            for (FeedbackQuestion q : questions) {
                Map<String, Object> qStat = new LinkedHashMap<>();
                qStat.put("questionId", q.getId());
                qStat.put("questionText", q.getQuestionText());
                qStat.put("questionType", q.getQuestionType());
                List<FeedbackResponse> responses = responseRepository.findByQuestionId(q.getId());
                qStat.put("responseCount", responses.size());
                if ("RATING".equals(q.getQuestionType())) {
                    double avg = responses.stream()
                        .filter(r -> r.getRatingResponse() != null)
                        .mapToInt(FeedbackResponse::getRatingResponse).average().orElse(0.0);
                    qStat.put("averageRating", Math.round(avg * 10.0) / 10.0);
                }
                questionStats.add(qStat);
            }
        }
        analytics.put("questionStats", questionStats);
        return analytics;
    }

    @Transactional
    public FeedbackForm createFeedbackForm(Long eventId, String title, String description,
                                            List<Map<String, Object>> questions) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new ResourceNotFoundException("Event", eventId));

        FeedbackForm form = FeedbackForm.builder()
            .event(event).title(title).description(description).isActive(true).build();
        form = formRepository.save(form);

        int order = 0;
        for (Map<String, Object> q : questions) {
            FeedbackQuestion question = FeedbackQuestion.builder()
                .form(form)
                .questionText((String) q.get("questionText"))
                .questionType((String) q.getOrDefault("questionType", "TEXT"))
                .isRequired((Boolean) q.getOrDefault("isRequired", true))
                .sortOrder(order++)
                .options((String) q.get("options")).build();
            questionRepository.save(question);
        }

        List<Long> attendeeIds = attendanceRepository.findByEventId(eventId)
            .stream().map(a -> a.getUser().getId()).toList();
        if (!attendeeIds.isEmpty()) {
            notificationService.broadcastToUsers(attendeeIds,
                "Feedback Requested: " + event.getTitle(),
                "Please share your experience at '" + event.getTitle() + "'. Your feedback helps us improve!",
                NotificationType.FEEDBACK_REQUEST, eventId);
        }

        return form;
    }

    private UserDetailsImpl getCurrentUser() {
        return (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
