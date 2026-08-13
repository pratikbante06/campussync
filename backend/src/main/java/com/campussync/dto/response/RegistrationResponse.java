package com.campussync.dto.response;

import com.campussync.enums.RegistrationStatus;
import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RegistrationResponse {
    private Long id;
    private Long userId;
    private String userName;
    private String userEmail;
    private Long eventId;
    private String eventTitle;
    private String eventVenue;
    private LocalDateTime eventStartTime;
    private RegistrationStatus status;
    private String qrToken;
    private String qrImageBase64;
    private LocalDateTime registeredAt;
}
