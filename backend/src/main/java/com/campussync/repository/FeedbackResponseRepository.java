package com.campussync.repository;

import com.campussync.entity.FeedbackResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FeedbackResponseRepository extends JpaRepository<FeedbackResponse, Long> {
    List<FeedbackResponse> findByEventIdAndUserId(Long eventId, Long userId);
    boolean existsByQuestionIdAndUserId(Long questionId, Long userId);

    @Query("SELECT AVG(fr.ratingResponse) FROM FeedbackResponse fr WHERE fr.event.id = :eventId AND fr.ratingResponse IS NOT NULL")
    Double findAverageRatingByEventId(@Param("eventId") Long eventId);

    @Query("SELECT COUNT(DISTINCT fr.user.id) FROM FeedbackResponse fr WHERE fr.event.id = :eventId")
    long countDistinctRespondentsByEventId(@Param("eventId") Long eventId);

    List<FeedbackResponse> findByQuestionId(Long questionId);
}
