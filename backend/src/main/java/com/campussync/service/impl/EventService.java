package com.campussync.service.impl;

import com.campussync.dto.request.EligibilityRuleRequest;
import com.campussync.dto.request.EventRequest;
import com.campussync.dto.response.EligibilityRuleResponse;
import com.campussync.dto.response.EventResponse;
import com.campussync.entity.*;
import com.campussync.enums.*;
import com.campussync.exception.BusinessException;
import com.campussync.exception.ResourceNotFoundException;
import com.campussync.exception.UnauthorizedException;
import com.campussync.repository.*;
import com.campussync.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final EventCategoryRepository categoryRepository;
    private final EventEligibilityRepository eligibilityRepository;
    private final RegistrationRepository registrationRepository;
    private final AttendanceRepository attendanceRepository;
    private final NotificationService notificationService;

    @Transactional
    public EventResponse createEvent(EventRequest request) {
        UserDetailsImpl current = getCurrentUser();
        User organizer = userRepository.findById(current.getId())
            .orElseThrow(() -> new ResourceNotFoundException("User", current.getId()));

        // Department admin scope check
        if (current.getRole() == Role.DEPARTMENT_ADMIN && request.getDepartmentId() != null) {
            if (!request.getDepartmentId().equals(current.getDepartmentId())) {
                throw new UnauthorizedException("You can only create events for your own department.");
            }
        }

        Department department = null;
        if (request.getDepartmentId() != null) {
            department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", request.getDepartmentId()));
        }

        EventCategory category = null;
        if (request.getCategoryId() != null) {
            category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", request.getCategoryId()));
        }

        if (request.getStartTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Event start time cannot be in the past.");
        }
        if (request.getEndTime().isBefore(request.getStartTime())) {
            throw new BusinessException("Event end time must be after start time.");
        }

        Event event = Event.builder()
            .title(request.getTitle())
            .description(request.getDescription())
            .shortDescription(request.getShortDescription())
            .department(department)
            .category(category)
            .organizer(organizer)
            .venue(request.getVenue())
            .startTime(request.getStartTime())
            .endTime(request.getEndTime())
            .registrationDeadline(request.getRegistrationDeadline())
            .maxCapacity(request.getMaxCapacity())
            .status(request.getStatus() != null ? request.getStatus() : EventStatus.PUBLISHED)
            .visibility(request.getVisibility() != null ? request.getVisibility() : EventVisibility.PUBLIC)
            .imageUrl(request.getImageUrl())
            .isFeatured(request.getIsFeatured() != null ? request.getIsFeatured() : false)
            .tags(request.getTags())
            .expectedAttendance(request.getExpectedAttendance())
            .foodRequired(request.getFoodRequired() != null ? request.getFoodRequired() : false)
            .seatingCapacity(request.getSeatingCapacity())
            .budgetAllocated(request.getBudgetAllocated())
            .build();

        event = eventRepository.save(event);
        saveEligibilityRules(event, request.getEligibilityRules());
        return toResponse(event, current.getId());
    }

    @Transactional
    public EventResponse updateEvent(Long eventId, EventRequest request) {
        UserDetailsImpl current = getCurrentUser();
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new ResourceNotFoundException("Event", eventId));

        // Enforce department scope
        enforceEventAccess(event, current);

        if (request.getDepartmentId() != null) {
            Department dept = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department", request.getDepartmentId()));
            event.setDepartment(dept);
        }
        if (request.getCategoryId() != null) {
            EventCategory cat = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", request.getCategoryId()));
            event.setCategory(cat);
        }

        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setShortDescription(request.getShortDescription());
        event.setVenue(request.getVenue());
        event.setStartTime(request.getStartTime());
        event.setEndTime(request.getEndTime());
        event.setRegistrationDeadline(request.getRegistrationDeadline());
        event.setMaxCapacity(request.getMaxCapacity());
        if (request.getStatus() != null) event.setStatus(request.getStatus());
        if (request.getVisibility() != null) event.setVisibility(request.getVisibility());
        if (request.getImageUrl() != null) event.setImageUrl(request.getImageUrl());
        if (request.getIsFeatured() != null) event.setIsFeatured(request.getIsFeatured());
        event.setTags(request.getTags());
        event.setExpectedAttendance(request.getExpectedAttendance());
        event.setFoodRequired(request.getFoodRequired() != null ? request.getFoodRequired() : false);
        event.setSeatingCapacity(request.getSeatingCapacity());
        event.setBudgetAllocated(request.getBudgetAllocated());
        event = eventRepository.save(event);

        // Update eligibility rules
        eligibilityRepository.deleteByEventId(eventId);
        saveEligibilityRules(event, request.getEligibilityRules());

        // Notify registered users of the update
        List<Long> registeredUserIds = registrationRepository.findByEventId(eventId)
            .stream().map(r -> r.getUser().getId()).collect(Collectors.toList());
        if (!registeredUserIds.isEmpty()) {
            notificationService.broadcastToUsers(registeredUserIds,
                "Event Updated: " + event.getTitle(),
                "The event '" + event.getTitle() + "' has been updated. Please check the latest details.",
                NotificationType.EVENT_UPDATED, eventId);
        }

        return toResponse(event, current.getId());
    }

    @Transactional
    public void deleteEvent(Long eventId) {
        UserDetailsImpl current = getCurrentUser();
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new ResourceNotFoundException("Event", eventId));
        enforceEventAccess(event, current);

        // Notify registered users
        List<Long> registeredUserIds = registrationRepository.findByEventId(eventId)
            .stream().map(r -> r.getUser().getId()).collect(Collectors.toList());
        if (!registeredUserIds.isEmpty()) {
            notificationService.broadcastToUsers(registeredUserIds,
                "Event Cancelled: " + event.getTitle(),
                "We regret to inform you that the event '" + event.getTitle() + "' has been cancelled.",
                NotificationType.EVENT_CANCELLED, null);
        }

        event.setStatus(EventStatus.CANCELLED);
        eventRepository.save(event);
    }

    @Transactional(readOnly = true)
    public EventResponse getEventById(Long eventId) {
        UserDetailsImpl current = getCurrentUserOrNull();
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new ResourceNotFoundException("Event", eventId));
        return toResponse(event, current != null ? current.getId() : null);
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getFeaturedEvents() {
        UserDetailsImpl current = getCurrentUserOrNull();
        Long userId = current != null ? current.getId() : null;
        return eventRepository.findFeaturedEvents()
            .stream().map(e -> toResponse(e, userId)).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getUpcomingPublicEvents(int limit) {
        UserDetailsImpl current = getCurrentUserOrNull();
        Long userId = current != null ? current.getId() : null;
        return eventRepository.findUpcomingPublicEvents(
                LocalDateTime.now(), PageRequest.of(0, limit))
            .stream().map(e -> toResponse(e, userId)).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<EventResponse> getAllPublicEvents(int page, int size, String sortBy) {
        UserDetailsImpl current = getCurrentUserOrNull();
        Long userId = current != null ? current.getId() : null;
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).descending());
        return eventRepository.findByStatusAndVisibility(EventStatus.PUBLISHED, EventVisibility.PUBLIC, pageable)
            .map(e -> toResponse(e, userId));
    }

    @Transactional(readOnly = true)
    public Page<EventResponse> searchEvents(String query, int page, int size) {
        UserDetailsImpl current = getCurrentUserOrNull();
        Long userId = current != null ? current.getId() : null;
        Pageable pageable = PageRequest.of(page, size);
        return eventRepository.searchPublicEvents(query, pageable)
            .map(e -> toResponse(e, userId));
    }

    @Transactional(readOnly = true)
    public Page<EventResponse> getAdminEvents(int page, int size) {
        UserDetailsImpl current = getCurrentUser();
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        if (current.getRole() == Role.DEPARTMENT_ADMIN && current.getDepartmentId() != null) {
            return eventRepository.findByDepartmentIdAndStatus(current.getDepartmentId(), pageable)
                .map(e -> toResponse(e, current.getId()));
        }
        return eventRepository.findAll(pageable).map(e -> toResponse(e, current.getId()));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getPublicStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEvents", eventRepository.countActiveEvents());
        stats.put("totalStudents", userRepository.countByRole(Role.STUDENT));
        stats.put("totalRegistrations", registrationRepository.count());
        stats.put("totalDepartments", departmentRepository.count());
        stats.put("upcomingEvents", eventRepository.findUpcomingPublicEvents(
            LocalDateTime.now(), PageRequest.of(0, 100)).size());
        return stats;
    }

    // ---- Eligibility Check ----
    public boolean isStudentEligible(User student, Event event) {
        List<EventEligibility> rules = eligibilityRepository.findByEventId(event.getId());
        if (rules.isEmpty()) return true; // No restrictions = anyone eligible

        for (EventEligibility rule : rules) {
            boolean deptMatch = rule.getDepartment() == null ||
                (student.getDepartment() != null &&
                 student.getDepartment().getId().equals(rule.getDepartment().getId()));
            boolean yearMatch = rule.getYearOfStudy() == null ||
                rule.getYearOfStudy().equals(student.getYearOfStudy());
            boolean branchMatch = rule.getBranch() == null ||
                rule.getBranch().equalsIgnoreCase(student.getBranch());
            boolean courseMatch = rule.getCourse() == null ||
                rule.getCourse().equalsIgnoreCase(student.getCourse());

            if (deptMatch && yearMatch && branchMatch && courseMatch) return true;
        }
        return false;
    }

    private void saveEligibilityRules(Event event, List<EligibilityRuleRequest> rules) {
        if (rules == null || rules.isEmpty()) return;
        for (EligibilityRuleRequest r : rules) {
            Department dept = null;
            if (r.getDepartmentId() != null) {
                dept = departmentRepository.findById(r.getDepartmentId()).orElse(null);
            }
            EventEligibility rule = EventEligibility.builder()
                .event(event).department(dept)
                .yearOfStudy(r.getYearOfStudy())
                .branch(r.getBranch()).course(r.getCourse())
                .customCriteria(r.getCustomCriteria()).build();
            eligibilityRepository.save(rule);
        }
    }

    private void enforceEventAccess(Event event, UserDetailsImpl current) {
        if (current.getRole() == Role.SUPER_ADMIN || current.getRole() == Role.FACULTY) return;
        if (current.getRole() == Role.DEPARTMENT_ADMIN) {
            if (event.getDepartment() == null ||
                !event.getDepartment().getId().equals(current.getDepartmentId())) {
                throw new UnauthorizedException("You can only manage events in your own department.");
            }
        }
        if (!event.getOrganizer().getId().equals(current.getId())) {
            throw new UnauthorizedException("You do not have permission to modify this event.");
        }
    }

    public EventResponse toResponse(Event e, Long currentUserId) {
        long registered = registrationRepository.countConfirmedByEventId(e.getId());
        long checkedIn = attendanceRepository.countCheckedInByEventId(e.getId());
        long available = e.getMaxCapacity() != null ? Math.max(0, e.getMaxCapacity() - registered) : 999;

        boolean isRegistered = false;
        boolean hasAttended = false;
        if (currentUserId != null) {
            isRegistered = registrationRepository.existsByUserIdAndEventId(currentUserId, e.getId());
            hasAttended = attendanceRepository.existsByUserIdAndEventId(currentUserId, e.getId());
        }

        List<EligibilityRuleResponse> eligRules = eligibilityRepository.findByEventId(e.getId())
            .stream().map(r -> EligibilityRuleResponse.builder()
                .id(r.getId())
                .departmentId(r.getDepartment() != null ? r.getDepartment().getId() : null)
                .departmentName(r.getDepartment() != null ? r.getDepartment().getName() : null)
                .yearOfStudy(r.getYearOfStudy()).branch(r.getBranch())
                .course(r.getCourse()).customCriteria(r.getCustomCriteria()).build())
            .collect(Collectors.toList());

        return EventResponse.builder()
            .id(e.getId()).title(e.getTitle()).description(e.getDescription())
            .shortDescription(e.getShortDescription())
            .departmentId(e.getDepartment() != null ? e.getDepartment().getId() : null)
            .departmentName(e.getDepartment() != null ? e.getDepartment().getName() : null)
            .categoryId(e.getCategory() != null ? e.getCategory().getId() : null)
            .categoryName(e.getCategory() != null ? e.getCategory().getName() : null)
            .categoryColor(e.getCategory() != null ? e.getCategory().getColorHex() : null)
            .organizerId(e.getOrganizer().getId()).organizerName(e.getOrganizer().getName())
            .venue(e.getVenue()).startTime(e.getStartTime()).endTime(e.getEndTime())
            .registrationDeadline(e.getRegistrationDeadline())
            .maxCapacity(e.getMaxCapacity()).status(e.getStatus()).visibility(e.getVisibility())
            .imageUrl(e.getImageUrl()).isFeatured(e.getIsFeatured()).tags(e.getTags())
            .expectedAttendance(e.getExpectedAttendance()).foodRequired(e.getFoodRequired())
            .seatingCapacity(e.getSeatingCapacity()).budgetAllocated(e.getBudgetAllocated())
            .createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt())
            .registeredCount(registered).checkedInCount(checkedIn).availableSeats(available)
            .isRegistered(isRegistered).hasAttended(hasAttended)
            .eligibilityRules(eligRules).build();
    }

    private UserDetailsImpl getCurrentUser() {
        return (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    private UserDetailsImpl getCurrentUserOrNull() {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof UserDetailsImpl) return (UserDetailsImpl) principal;
        } catch (Exception ignored) {}
        return null;
    }
}
