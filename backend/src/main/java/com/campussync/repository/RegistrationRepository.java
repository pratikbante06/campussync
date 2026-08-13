package com.campussync.repository;

import com.campussync.entity.Registration;
import com.campussync.enums.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    Optional<Registration> findByUserIdAndEventId(Long userId, Long eventId);
    boolean existsByUserIdAndEventId(Long userId, Long eventId);
    List<Registration> findByUserId(Long userId);
    List<Registration> findByEventId(Long eventId);
    Optional<Registration> findByQrToken(String qrToken);

    @Query("SELECT COUNT(r) FROM Registration r WHERE r.event.id = :eventId AND r.status = 'CONFIRMED'")
    long countConfirmedByEventId(@Param("eventId") Long eventId);

    @Query("SELECT r FROM Registration r WHERE r.event.id = :eventId AND r.status = :status")
    List<Registration> findByEventIdAndStatus(@Param("eventId") Long eventId, @Param("status") RegistrationStatus status);

    @Query("SELECT COUNT(r) FROM Registration r WHERE r.user.id = :userId AND r.status = 'CONFIRMED'")
    long countByUserIdAndStatusConfirmed(@Param("userId") Long userId);
}
