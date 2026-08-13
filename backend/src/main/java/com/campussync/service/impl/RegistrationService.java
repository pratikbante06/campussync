package com.campussync.service.impl;

import com.campussync.dto.response.RegistrationResponse;
import com.campussync.entity.*;
import com.campussync.enums.*;
import com.campussync.exception.*;
import com.campussync.repository.*;
import com.campussync.security.UserDetailsImpl;
import com.campussync.util.QrCodeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final AttendanceRepository attendanceRepository;
    private final NotificationService notificationService;
    private final EventService eventService;
    private final QrCodeUtil qrCodeUtil;

    @Transactional
    public RegistrationResponse registerForEvent(Long eventId) {
        UserDetailsImpl current = getCurrentUser();
        User user = userRepository.findById(current.getId())
            .orElseThrow(() -> new ResourceNotFoundException("User", current.getId()));
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new ResourceNotFoundException("Event", eventId));

        // Status checks
        if (event.getStatus() != EventStatus.PUBLISHED) {
            throw new BusinessException("This event is not accepting registrations.");
        }
        if (event.getRegistrationDeadline() != null &&
            LocalDateTime.now().isAfter(event.getRegistrationDeadline())) {
            throw new BusinessException("Registration deadline has passed for this event.");
        }
        if (registrationRepository.existsByUserIdAndEventId(user.getId(), eventId)) {
            throw new BusinessException("You are already registered for this event.");
        }

        // Capacity check (optimistic: race condition guarded by unique constraint)
        if (event.getMaxCapacity() != null) {
            long confirmed = registrationRepository.countConfirmedByEventId(eventId);
            if (confirmed >= event.getMaxCapacity()) {
                throw new BusinessException("This event is fully booked. No seats available.");
            }
        }

        // Eligibility check for students
        if (user.getRole() == Role.STUDENT && !eventService.isStudentEligible(user, event)) {
            throw new BusinessException(
                "You are not eligible to register for this event based on department, year, or branch criteria.");
        }

        // Generate QR token and image
        String token = qrCodeUtil.generateToken();
        String qrContent = "CAMPUSSYNC|EVENT:" + eventId + "|USER:" + user.getId() + "|TOKEN:" + token;
        String qrBase64 = qrCodeUtil.generateQrBase64(qrContent);

        Registration reg = Registration.builder()
            .user(user).event(event)
            .status(RegistrationStatus.CONFIRMED)
            .qrToken(token).qrImageBase64(qrBase64).build();

        reg = registrationRepository.save(reg);

        notificationService.createNotification(user.getId(),
            "Registration Confirmed: " + event.getTitle(),
            "You have successfully registered for '" + event.getTitle() +
            "' on " + event.getStartTime().toLocalDate() + " at " + event.getVenue() + ".",
            NotificationType.REGISTRATION_CONFIRMED, eventId);

        return toResponse(reg);
    }

    @Transactional
    public void cancelRegistration(Long eventId) {
        UserDetailsImpl current = getCurrentUser();
        Registration reg = registrationRepository.findByUserIdAndEventId(current.getId(), eventId)
            .orElseThrow(() -> new ResourceNotFoundException("Registration not found for this event."));

        if (reg.getStatus() == RegistrationStatus.CANCELLED) {
            throw new BusinessException("This registration is already cancelled.");
        }

        // Cannot cancel after event starts
        if (LocalDateTime.now().isAfter(reg.getEvent().getStartTime())) {
            throw new BusinessException("Cannot cancel registration after the event has started.");
        }

        reg.setStatus(RegistrationStatus.CANCELLED);
        reg.setCancelledAt(LocalDateTime.now());
        registrationRepository.save(reg);

        notificationService.createNotification(current.getId(),
            "Registration Cancelled: " + reg.getEvent().getTitle(),
            "Your registration for '" + reg.getEvent().getTitle() + "' has been cancelled.",
            NotificationType.REGISTRATION_CANCELLED, eventId);
    }

    @Transactional(readOnly = true)
    public List<RegistrationResponse> getMyRegistrations() {
        UserDetailsImpl current = getCurrentUser();
        return registrationRepository.findByUserId(current.getId())
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RegistrationResponse> getEventRegistrations(Long eventId) {
        UserDetailsImpl current = getCurrentUser();
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new ResourceNotFoundException("Event", eventId));

        if (current.getRole() == Role.DEPARTMENT_ADMIN) {
            if (event.getDepartment() == null || !event.getDepartment().getId().equals(current.getDepartmentId())) {
                throw new UnauthorizedException("You can only view registrations for your department's events.");
            }
        } else if (current.getRole() == Role.STUDENT) {
            throw new UnauthorizedException("Students cannot view all registrations for an event.");
        }

        return registrationRepository.findByEventId(eventId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private RegistrationResponse toResponse(Registration r) {
        return RegistrationResponse.builder()
            .id(r.getId())
            .userId(r.getUser().getId()).userName(r.getUser().getName())
            .userEmail(r.getUser().getEmail())
            .eventId(r.getEvent().getId()).eventTitle(r.getEvent().getTitle())
            .eventVenue(r.getEvent().getVenue())
            .eventStartTime(r.getEvent().getStartTime())
            .status(r.getStatus())
            .qrToken(r.getQrToken()).qrImageBase64(r.getQrImageBase64())
            .registeredAt(r.getRegisteredAt()).build();
    }

    private UserDetailsImpl getCurrentUser() {
        return (UserDetailsImpl) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
