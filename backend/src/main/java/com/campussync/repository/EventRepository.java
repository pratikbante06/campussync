package com.campussync.repository;

import com.campussync.entity.Event;
import com.campussync.enums.EventStatus;
import com.campussync.enums.EventVisibility;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    Page<Event> findByStatusAndVisibility(EventStatus status, EventVisibility visibility, Pageable pageable);

    @Query("SELECT e FROM Event e WHERE e.status = 'PUBLISHED' AND (e.visibility = 'PUBLIC' OR e.department.id = :deptId) ORDER BY e.startTime ASC")
    List<Event> findVisibleEventsForDepartment(@Param("deptId") Long deptId, Pageable pageable);

    @Query("SELECT e FROM Event e WHERE e.status = 'PUBLISHED' AND e.visibility = 'PUBLIC' AND e.startTime > :now ORDER BY e.startTime ASC")
    List<Event> findUpcomingPublicEvents(@Param("now") LocalDateTime now, Pageable pageable);

    @Query("SELECT e FROM Event e WHERE e.isFeatured = true AND e.status = 'PUBLISHED' ORDER BY e.startTime ASC")
    List<Event> findFeaturedEvents();

    List<Event> findByDepartmentId(Long departmentId);

    List<Event> findByOrganizerId(Long organizerId);

    @Query("SELECT e FROM Event e WHERE e.status = 'PUBLISHED' AND e.startTime BETWEEN :start AND :end")
    List<Event> findEventsBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT COUNT(e) FROM Event e WHERE e.status != 'CANCELLED'")
    long countActiveEvents();

    @Query("SELECT e FROM Event e WHERE e.status = 'PUBLISHED' AND (e.title LIKE %:q% OR e.description LIKE %:q%) AND e.visibility = 'PUBLIC'")
    Page<Event> searchPublicEvents(@Param("q") String query, Pageable pageable);

    @Query("SELECT e FROM Event e WHERE e.department.id = :deptId AND e.status = 'PUBLISHED'")
    Page<Event> findByDepartmentIdAndStatus(@Param("deptId") Long deptId, Pageable pageable);
}
