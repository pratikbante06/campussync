package com.campussync.repository;

import com.campussync.entity.FeedbackForm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FeedbackFormRepository extends JpaRepository<FeedbackForm, Long> {
    Optional<FeedbackForm> findByEventIdAndIsActive(Long eventId, Boolean isActive);
    List<FeedbackForm> findByEventId(Long eventId);
}
