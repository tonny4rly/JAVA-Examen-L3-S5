package res.project.reservation_place.service;

import res.project.reservation_place.model.EventStatus;
import res.project.reservation_place.model.Event;
import res.project.reservation_place.repository.EventRepository;
import res.project.reservation_place.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class EventSchedulerService {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Scheduled(fixedDelay = 60000) // Tous les jours à 18h
    @Transactional
    public void updateCompletedEvents() {
        // Récupérer les événements qui viennent de se terminer
        List<Event> expiredEvents = eventRepository.findExpiredPublishedEvents(LocalDateTime.now());
        
        for (Event event : expiredEvents) {
            // 1. Marquer l'événement comme COMPLETED
            event.setStatus(EventStatus.COMPLETED);
            eventRepository.save(event);
            
            // 2. Expirer toutes les réservations CONFIRMÉES de cet événement
            int expiredCount = reservationRepository.expireReservationsByEventId(event.getId());
            
            System.out.println("Événement terminé: " + event.getTitle() + 
                               " - " + expiredCount + " réservation(s) expirée(s)");
        }
    }
}