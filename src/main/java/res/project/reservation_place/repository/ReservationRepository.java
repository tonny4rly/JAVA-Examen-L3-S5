package res.project.reservation_place.repository;

import res.project.reservation_place.model.Reservation;
import res.project.reservation_place.model.ReservationStatus;
import res.project.reservation_place.model.User;
import res.project.reservation_place.model.Event;

import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    
    // Pour USER - trié par date décroissante
    Page<Reservation> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    Page<Reservation> findByUserAndStatusOrderByCreatedAtDesc(User user, ReservationStatus status, Pageable pageable);
    Page<Reservation> findByUserAndEventTitleContainingIgnoreCaseOrderByCreatedAtDesc(User user, String title, Pageable pageable);
    Page<Reservation> findByUserAndEventTitleContainingIgnoreCaseAndStatusOrderByCreatedAtDesc(User user, String title, ReservationStatus status, Pageable pageable);
    
    // Pour event-details - réservations d'un événement
    Page<Reservation> findByEventIdOrderByCreatedAtDesc(Long eventId, Pageable pageable);
    
    // Anciennes méthodes (gardées pour compatibilité)
    List<Reservation> findByUser(User user);
    List<Reservation> findByEvent(Event event);
    List<Reservation> findByUserAndStatus(User user, ReservationStatus status);
    List<Reservation> findByEventAndStatus(Event event, ReservationStatus status);
    Optional<Reservation> findByBookingReference(String bookingReference);
    boolean existsByUserAndEventAndStatus(User user, Event event, ReservationStatus status);
    long countByEventAndStatus(Event event, ReservationStatus status);
    Page<Reservation> findByEventId(Long eventId, Pageable pageable);
    Page<Reservation> findByUser(User user, Pageable pageable);
    Page<Reservation> findByUserAndStatus(User user, ReservationStatus status, Pageable pageable);
    Page<Reservation> findByUserAndEventTitleContainingIgnoreCase(User user, String title, Pageable pageable);
    Page<Reservation> findByUserAndEventTitleContainingIgnoreCaseAndStatus(User user, String title, ReservationStatus status, Pageable pageable);

    @Modifying
    @Transactional
    @Query("UPDATE Reservation r SET r.status = 'EXPIRED' WHERE r.event.id = :eventId AND r.status = 'CONFIRMED'")
    int expireReservationsByEventId(@Param("eventId") Long eventId);
}