package res.project.reservation_place.controller;

import java.util.List; 

import res.project.reservation_place.model.Role;
import res.project.reservation_place.service.ReservationService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import res.project.reservation_place.model.Event;
import res.project.reservation_place.model.EventStatus;
import res.project.reservation_place.model.Reservation;
import res.project.reservation_place.model.User;
import res.project.reservation_place.service.EventService;
import res.project.reservation_place.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
@RequestMapping("/events")
public class EventController {
    
    private static final Logger log = LoggerFactory.getLogger(EventController.class);

    @Autowired
    private EventService eventService;
    
    @Autowired
    private UserService userService;

    @Autowired
    private ReservationService reservationService;
    
@GetMapping
public String listEvents(@RequestParam(required = false) String status,
                         @RequestParam(required = false) String search,
                         @RequestParam(defaultValue = "0") int page,
                         @RequestParam(defaultValue = "6") int size,
                         Model model) {
    Page<Event> eventsPage;
    Pageable pageable = PageRequest.of(page, size);
    
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    boolean isAdmin = false;
    if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
        User user = userService.getUserByEmail(auth.getName());
        model.addAttribute("currentUser", user);
        isAdmin = (user.getRole() == Role.ADMIN);
    }
    
    // Gestion de la recherche avec ou sans status
    if (status != null && !status.isEmpty()) {
        try {
            EventStatus eventStatus = EventStatus.valueOf(status);
            if (search != null && !search.isEmpty()) {
                // Recherche avec status et mot clé
                eventsPage = eventService.searchEventsByTitleAndStatus(search, eventStatus, pageable);
            } else {
                // Filtre par status seulement
                eventsPage = eventService.getEventsByStatusPageable(eventStatus, pageable);
            }
        } catch (IllegalArgumentException e) {
            eventsPage = eventService.getPublishedEventsPageable(pageable);
        }
    } else {
        if (search != null && !search.isEmpty()) {
            // Recherche sans status
            eventsPage = eventService.searchEventsByTitle(search, pageable);
        } else {
            // Pas de recherche, pas de status
            if (isAdmin) {
                eventsPage = eventService.getAllEventsPageable(pageable);
            } else {
                eventsPage = eventService.getPublishedEventsPageable(pageable);
            }
        }
    }
    
    model.addAttribute("events", eventsPage.getContent());
    model.addAttribute("currentPage", page);
    model.addAttribute("totalPages", eventsPage.getTotalPages());
    model.addAttribute("totalItems", eventsPage.getTotalElements());
    model.addAttribute("pageSize", size);
    model.addAttribute("status", status);
    model.addAttribute("search", search);
    
    return "event-list";
}
    
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
        User user = userService.getUserByEmail(auth.getName());
        model.addAttribute("currentUser", user);
    }
        model.addAttribute("event", new Event());
        return "event-form";
    }
    
    
@PostMapping("/create")
public String createEvent(@ModelAttribute Event event, RedirectAttributes redirectAttributes) {
    try {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User organizer = userService.getUserByEmail(auth.getName());
        eventService.createEvent(event, organizer.getId());
        redirectAttributes.addFlashAttribute("success", "Événement créé avec succès !");
        return "redirect:/events";
    } catch (Exception e) {
        redirectAttributes.addFlashAttribute("error", e.getMessage());
        return "redirect:/events/create";
    }
}
    
    @GetMapping("/{id}")
public String showEventDetails(@PathVariable Long id, 
                               @RequestParam(defaultValue = "0") int page,
                               Model model) {
    Event event = eventService.getEventById(id);
    
    // Récupérer les réservations paginées
    Pageable pageable = PageRequest.of(page, 10);
    Page<Reservation> reservationsPage = reservationService.getReservationsByEventPageable(id, pageable);
    
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
        User user = userService.getUserByEmail(auth.getName());
        model.addAttribute("currentUser", user);
    }
        System.out.println("Nombre total de réservations pour l'événement " + id + " : " + reservationsPage.getTotalElements());
    model.addAttribute("event", event);
    model.addAttribute("reservations", reservationsPage.getContent());
    model.addAttribute("currentPage", page);
    model.addAttribute("totalPages", reservationsPage.getTotalPages());
    
    return "event-details";
}
    
   @GetMapping("/edit/{id}")
public String showEditForm(@PathVariable Long id, Model model) {
    Event event = eventService.getEventById(id);
    model.addAttribute("event", event);
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
        User user = userService.getUserByEmail(auth.getName());
        model.addAttribute("currentUser", user);
    }
    return "event-form";
}
    
    @PostMapping("/update/{id}")
    public String updateEvent(@PathVariable Long id, @ModelAttribute Event event, RedirectAttributes redirectAttributes) {
        try {
            eventService.updateEvent(id, event);
            redirectAttributes.addFlashAttribute("success", "Événement modifié avec succès !");
            return "redirect:/events/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/events/edit/" + id;
        }
    }
    
    @GetMapping("/publish/{id}")
    public String publishEvent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            eventService.publishEvent(id);
            redirectAttributes.addFlashAttribute("success", "Événement publié !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/events";
    }
    
    @GetMapping("/delete/{id}")
    public String deleteEvent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            eventService.deleteEvent(id);
            redirectAttributes.addFlashAttribute("success", "Événement supprimé !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/events";
    }

    @GetMapping("/{id}/reservations")
public String showEventReservations(@PathVariable Long id, 
                                    @RequestParam(defaultValue = "0") int page,
                                    Model model) {
    Event event = eventService.getEventById(id);
    Pageable pageable = PageRequest.of(page, 10);
    Page<Reservation> reservationsPage = reservationService.getReservationsByEventPageable(id, pageable);
    
    model.addAttribute("event", event);
    model.addAttribute("reservations", reservationsPage.getContent());
    model.addAttribute("currentPage", page);
    model.addAttribute("totalPages", reservationsPage.getTotalPages());
    model.addAttribute("totalItems", reservationsPage.getTotalElements());
    
    return "event-reservations";
}
}