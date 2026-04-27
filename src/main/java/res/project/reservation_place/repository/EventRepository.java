package res.project.reservation_place.repository;

import res.project.reservation_place.model.Event;
import res.project.reservation_place.model.EventStatus;
import res.project.reservation_place.model.Reservation;
import res.project.reservation_place.model.User;

import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

    import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    
    List<Event> findByStatus(EventStatus status);
    
    List<Event> findByOrganizer(User organizer);
    
    List<Event> findByStartDateBetween(LocalDateTime start, LocalDateTime end);
    
    List<Event> findByStatusAndStartDateAfter(EventStatus status, LocalDateTime date);
    
    List<Event> findByTitleContainingIgnoreCase(String title);


    Page<Event> findByStatus(EventStatus status, Pageable pageable);


    List<Event> findTop3ByStatusOrderByCreatedAtDesc(EventStatus status);

    Page<Event> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    Page<Event> findByTitleContainingIgnoreCaseAndStatus(String title, EventStatus status, Pageable pageable);

    @Modifying
    @Transactional
    @Query("UPDATE Event e SET e.status = 'COMPLETED' WHERE e.endDate < :now AND e.status = 'PUBLISHED'")
    int updateExpiredEventsToCompleted(@Param("now") LocalDateTime now);

    @Query("SELECT e FROM Event e WHERE e.endDate < :now AND e.status = 'PUBLISHED'")
    List<Event> findExpiredPublishedEvents(@Param("now") LocalDateTime now);
}