package res.project.reservation_place.service;

import res.project.reservation_place.model.Event;
import res.project.reservation_place.model.EventStatus;
import res.project.reservation_place.model.User;
import res.project.reservation_place.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Pageable;

@Service
public class EventService {
    
    @Autowired
    private EventRepository eventRepository;
    
    @Autowired
    private UserService userService;
    
    public Event createEvent(Event event, Long organizerId) {
        User organizer = userService.getUserById(organizerId);
        event.setOrganizer(organizer);
        event.setCurrentParticipants(0);
        event.setStatus(EventStatus.DRAFT);
        return eventRepository.save(event);
    }
    
    public Event getEventById(Long id) {
        return eventRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Event not found with id: " + id));
    }
    
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }
    
    public List<Event> getPublishedEvents() {
        return eventRepository.findByStatus(EventStatus.PUBLISHED);
    }
    
    public List<Event> getEventsByOrganizer(Long organizerId) {
        User organizer = userService.getUserById(organizerId);
        return eventRepository.findByOrganizer(organizer);
    }
    
    public Event updateEvent(Long id, Event eventDetails) {
        Event event = getEventById(id);
        event.setTitle(eventDetails.getTitle());
        event.setDescription(eventDetails.getDescription());
        event.setStartDate(eventDetails.getStartDate());
        event.setEndDate(eventDetails.getEndDate());
        event.setLocation(eventDetails.getLocation());
        event.setMaxParticipants(eventDetails.getMaxParticipants());
        event.setPrice(eventDetails.getPrice());
        return eventRepository.save(event);
    }
    
    public Event publishEvent(Long id) {
        Event event = getEventById(id);
        event.setStatus(EventStatus.PUBLISHED);
        return eventRepository.save(event);
    }
    
    public Event cancelEvent(Long id) {
        Event event = getEventById(id);
        event.setStatus(EventStatus.CANCELLED);
        return eventRepository.save(event);
    }
    
    public void deleteEvent(Long id) {
        eventRepository.deleteById(id);
    }
    
    public boolean checkAvailability(Event event, int requestedTickets) {
        return event.getCurrentParticipants() + requestedTickets <= event.getMaxParticipants();
    }
    
    public void incrementParticipants(Long eventId, int tickets) {
        Event event = getEventById(eventId);
        event.setCurrentParticipants(event.getCurrentParticipants() + tickets);
        eventRepository.save(event);
    }
    
    public void decrementParticipants(Long eventId, int tickets) {
        Event event = getEventById(eventId);
        event.setCurrentParticipants(event.getCurrentParticipants() - tickets);
        eventRepository.save(event);
    }
    public List<Event> getEventsByStatus(EventStatus status) {
    return eventRepository.findByStatus(status);
    }

    public Page<Event> getAllEventsPageable(Pageable pageable) {
        return eventRepository.findAll(pageable);
    }

    public Page<Event> getPublishedEventsPageable(Pageable pageable) {
        return eventRepository.findByStatus(EventStatus.PUBLISHED, pageable);
    }

    public Page<Event> getEventsByStatusPageable(EventStatus status, Pageable pageable) {
        return eventRepository.findByStatus(status, pageable);
    }

    public List<Event> getTop3RecentPublishedEvents() {
        return eventRepository.findTop3ByStatusOrderByCreatedAtDesc(EventStatus.PUBLISHED);
    }

   public Page<Event> searchEventsByTitle(String keyword, Pageable pageable) {
    if (keyword == null || keyword.isEmpty()) {
        return eventRepository.findAll(pageable);
    }
    return eventRepository.findByTitleContainingIgnoreCase(keyword, pageable);
}

    public Page<Event> searchEventsByTitleAndStatus(String keyword, EventStatus status, Pageable pageable) {
        if (keyword == null || keyword.isEmpty()) {
            return eventRepository.findByStatus(status, pageable);
        }
        return eventRepository.findByTitleContainingIgnoreCaseAndStatus(keyword, status, pageable);
    }
}