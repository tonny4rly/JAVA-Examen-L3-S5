package res.project.reservation_place.service;

import res.project.reservation_place.model.Reservation;
import res.project.reservation_place.model.ReservationStatus;
import res.project.reservation_place.model.User;
import res.project.reservation_place.model.Event;
import res.project.reservation_place.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

import org.springframework.data.domain.Pageable;

@Service
public class ReservationService {
    
    @Autowired
    private ReservationRepository reservationRepository;
    
    @Autowired
    private EventService eventService;
    
    @Autowired
    private UserService userService;
    
    @Transactional
    public Reservation createReservation(Long userId, Long eventId, int numberOfTickets) {
        User user = userService.getUserById(userId);
        Event event = eventService.getEventById(eventId);
        
        // Vérifier la disponibilité
        if (!eventService.checkAvailability(event, numberOfTickets)) {
            throw new RuntimeException("Not enough available places");
        }
        
        // Créer la réservation
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setEvent(event);
        reservation.setNumberOfTickets(numberOfTickets);
        reservation.setTotalPrice(event.getPrice() * numberOfTickets);
        
        Reservation savedReservation = reservationRepository.save(reservation);
        
        // Mettre à jour le nombre de participants
        eventService.incrementParticipants(eventId, numberOfTickets);
        
        return savedReservation;
    }
    
    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Reservation not found with id: " + id));
    }
    
    public Reservation getReservationByReference(String bookingReference) {
        return reservationRepository.findByBookingReference(bookingReference)
            .orElseThrow(() -> new RuntimeException("Reservation not found with reference: " + bookingReference));
    }
    
    public List<Reservation> getReservationsByUser(Long userId) {
        User user = userService.getUserById(userId);
        return reservationRepository.findByUser(user);
    }
    
    public List<Reservation> getReservationsByEvent(Long eventId) {
        Event event = eventService.getEventById(eventId);
        return reservationRepository.findByEvent(event);
    }
    
    @Transactional
    public void cancelReservation(Long id) {
        Reservation reservation = getReservationById(id);
        
        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new RuntimeException("Reservation already cancelled");
        }
        
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
        
        // Remettre les places disponibles
        eventService.decrementParticipants(reservation.getEvent().getId(), reservation.getNumberOfTickets());
    }
    
    public List<Reservation> getActiveReservationsByUser(Long userId) {
        User user = userService.getUserById(userId);
        return reservationRepository.findByUserAndStatus(user, ReservationStatus.CONFIRMED);
    }
    
    public long getReservationCountByEvent(Long eventId) {
        Event event = eventService.getEventById(eventId);
        return reservationRepository.countByEventAndStatus(event, ReservationStatus.CONFIRMED);
    }

    public Page<Reservation> getReservationsByEventPageable(Long eventId, Pageable pageable) {
        return reservationRepository.findByEventIdOrderByCreatedAtDesc(eventId, pageable);
    }   

    public Page<Reservation> getReservationsByUserPageable(Long userId, Pageable pageable) {
        User user = userService.getUserById(userId);
        return reservationRepository.findByUserOrderByCreatedAtDesc(user, pageable);
    }

    public Page<Reservation> searchReservationsByUser(Long userId, String status, String keyword, Pageable pageable) {
        User user = userService.getUserById(userId);
        ReservationStatus reservationStatus = null;
        
        if (status != null && !status.isEmpty()) {
            try {
                reservationStatus = ReservationStatus.valueOf(status);
            } catch (IllegalArgumentException e) {
                reservationStatus = null;
            }
        }
        
        if (keyword != null && !keyword.isEmpty()) {
            if (reservationStatus != null) {
                return reservationRepository.findByUserAndEventTitleContainingIgnoreCaseAndStatusOrderByCreatedAtDesc(user, keyword, reservationStatus, pageable);
            } else {
                return reservationRepository.findByUserAndEventTitleContainingIgnoreCaseOrderByCreatedAtDesc(user, keyword, pageable);
            }
        } else {
            if (reservationStatus != null) {
                return reservationRepository.findByUserAndStatusOrderByCreatedAtDesc(user, reservationStatus, pageable);
            } else {
                return reservationRepository.findByUserOrderByCreatedAtDesc(user, pageable);
            }
        }
    }
}