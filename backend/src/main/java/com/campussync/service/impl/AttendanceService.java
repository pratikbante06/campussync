package com.campussync.service.impl;

import com.campussync.dto.response.AttendanceResponse;
import com.campussync.entity.*;
import com.campussync.enums.*;
import com.campussync.exception.*;
import com.campussync.repository.*;
import com.campussync.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    /**
     * Called by admin scanning a QR code at the event entrance.
     * QR token format: CAMPUSSYNC|EVENT:<id>|USER:<id>|TOKEN:<token>
     */
    @Transactional
    public AttendanceResponse checkInByQr(String rawQrContent) {
        QrData qr = parseQr(rawQrContent);

        Event event = eventRepository.findById(qr.eventId)
            .orElseThrow(() -> new ResourceNotFoundException("Event", qr.eventId));
        User user = userRepository.findById(qr.userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", qr.userId));

        // Validate registration
        Registration reg = registrationRepository.findByQrToken(qr.token)
            .orElseThrow(() -> new BusinessException("Invalid or unrecognised QR code."));

        if (!reg.getUser().getId().equals(qr.userId) || !reg.getEvent().getId().equals(qr.eventId)) {
            throw new BusinessException("QR code does not match the provided event or user.");
        }
        if (reg.getStatus() != RegistrationStatus.CONFIRMED) {
            throw new BusinessException("This registration is not in a confirmed state.");
        }

        // Prevent duplicate check-in
        if (attendanceRepository.existsByUserIdAndEventId(qr.userId, qr.eventId)) {
            AttendanceRecord existing = attendanceRepository.findByUserIdAndEventId(qr.userId, qr.eventId).get();
            if (existing.getCheckOutTime() == null) {
                throw new BusinessException("Attendee " + user.getName() + " is already checked in.");
            } else {
                throw new BusinessException("Attendee " + user.getName() + " has already completed check-in and check-out.");
            }
        }

        AttendanceRecord record = AttendanceRecord.builder()
            .user(user).event(event)
            .status(AttendanceStatus.CHECKED_IN)
            .checkInTime(LocalDateTime.now())
            .qrTokenUsed(qr.token).build();

        record = attendanceRepository.save(record);

        notificationService.createNotification(user.getId(),
            "Attendance Confirmed: " + event.getTitle(),
            "Your attendance at '" + event.getTitle() + "' has been recorded. Welcome!",
            NotificationType.ATTENDANCE_CONFIRMED, event.getId());

        // Update reliability score: reward for attending
        updateReliabilityScore(user, true);

        return toResponse(record);
    }

    /**
     * Called by admin when attendee exits the event.
     */
    @Transactional
    public AttendanceResponse checkOut(Long userId, Long eventId) {
        AttendanceRecord record = attendanceRepository.findByUserIdAndEventId(userId, eventId)
            .orElseThrow(() -> new BusinessException("No check-in record found for this user and event."));

        if (record.getCheckOutTime() != null) {
            throw new BusinessException("This attendee has already checked out.");
        }

        record.setCheckOutTime(LocalDateTime.now());
        record.setStatus(AttendanceStatus.CHECKED_OUT);
        return toResponse(attendanceRepository.save(record));
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getEventAttendance(Long eventId) {
        enforceAdminScope(eventId);
        return attendanceRepository.findByEventId(eventId)
            .stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Marks absentees after event ends: people who registered but never checked in.
     * Reduces their reliability score.
     */
    @Transactional
    public void processAbsentees(Long eventId) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new ResourceNotFoundException("Event", eventId));

        if (event.getEndTime().isAfter(LocalDateTime.now())) {
            throw new BusinessException("Event has not ended yet.");
        }

        List<Registration> confirmed = registrationRepository.findByEventIdAndStatus(
            eventId, RegistrationStatus.CONFIRMED);

        for (Registration reg : confirmed) {
            boolean attended = attendanceRepository.existsByUserIdAndEventId(
                reg.getUser().getId(), eventId);
            if (!attended) {
                updateReliabilityScore(reg.getUser(), false);
            }
        }
    }

    private void updateReliabilityScore(User user, boolean attended) {
        double current = user.getReliabilityScore() != null ? user.getReliabilityScore() : 100.0;
        if (attended) {
            current = Math.min(100.0, current + 2.0);
        } else {
            current = Math.max(0.0, current - 10.0);
        }
        user.setReliabilityScore(current);
        userRepository.save(user);
    }

    private void enforceAdminScope(Long eventId) {
        UserDetailsImpl current = (UserDetailsImpl)
            SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (current.getRole() == Role.STUDENT) {
            throw new UnauthorizedException("Students cannot access attendance records.");
        }
    }

    private QrData parseQr(String raw) {
        try {
            // Format: CAMPUSSYNC|EVENT:1|USER:2|TOKEN:ABC123
            String[] parts = raw.split("\\|");
            Long eventId = Long.parseLong(parts[1].split(":")[1]);
            Long userId = Long.parseLong(parts[2].split(":")[1]);
            String token = parts[3].split(":")[1];
            return new QrData(eventId, userId, token);
        } catch (Exception e) {
            throw new BusinessException("Invalid QR code format. Please scan a valid CampusSync QR code.");
        }
    }

    private record QrData(Long eventId, Long userId, String token) {}

    private AttendanceResponse toResponse(AttendanceRecord r) {
        return AttendanceResponse.builder()
            .id(r.getId())
            .userId(r.getUser().getId()).userName(r.getUser().getName())
            .eventId(r.getEvent().getId()).eventTitle(r.getEvent().getTitle())
            .status(r.getStatus())
            .checkInTime(r.getCheckInTime()).checkOutTime(r.getCheckOutTime()).build();
    }
}
