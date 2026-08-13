package com.campussync.repository;

import com.campussync.entity.AttendanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<AttendanceRecord, Long> {
    Optional<AttendanceRecord> findByUserIdAndEventId(Long userId, Long eventId);
    boolean existsByUserIdAndEventId(Long userId, Long eventId);
    List<AttendanceRecord> findByEventId(Long eventId);
    Optional<AttendanceRecord> findByQrTokenUsed(String qrToken);

    @Query("SELECT COUNT(a) FROM AttendanceRecord a WHERE a.event.id = :eventId AND a.status = 'CHECKED_IN'")
    long countCheckedInByEventId(@Param("eventId") Long eventId);

    @Query("SELECT COUNT(a) FROM AttendanceRecord a WHERE a.event.id = :eventId AND a.checkOutTime IS NOT NULL")
    long countCheckedOutByEventId(@Param("eventId") Long eventId);

    @Query("SELECT COUNT(a) FROM AttendanceRecord a WHERE a.user.id = :userId")
    long countAttendedByUserId(@Param("userId") Long userId);
}
