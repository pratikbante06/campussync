package com.campussync.repository;

import com.campussync.entity.EventEligibility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EventEligibilityRepository extends JpaRepository<EventEligibility, Long> {
    List<EventEligibility> findByEventId(Long eventId);
    void deleteByEventId(Long eventId);
}
