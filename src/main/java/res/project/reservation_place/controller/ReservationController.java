package res.project.reservation_place.controller;

import res.project.reservation_place.model.Reservation;
import res.project.reservation_place.model.User;
import res.project.reservation_place.service.ReservationService;
import res.project.reservation_place.service.EmailService;
import res.project.reservation_place.service.EventService;
import res.project.reservation_place.service.UserService;
import res.project.reservation_place.service.QRCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import res.project.reservation_place.model.Role;

@Controller
@RequestMapping("/reservations")
public class ReservationController {
    
    @Autowired
    private ReservationService reservationService;
    
    @Autowired
    private EventService eventService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private QRCodeService qrCodeService;

    @Autowired
    private EmailService emailService;
    
    @GetMapping("/book")
    public String showBookingForm(@RequestParam Long eventId, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.getUserByEmail(auth.getName());
        
        model.addAttribute("userId", user.getId());
        model.addAttribute("event", eventService.getEventById(eventId));
        return "booking-form";
    }
    
   @PostMapping("/book")
    public String createReservation(@RequestParam Long eventId, 
                                    @RequestParam int numberOfTickets,
                                    RedirectAttributes redirectAttributes) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User user = userService.getUserByEmail(auth.getName());
            
            Reservation reservation = reservationService.createReservation(user.getId(), eventId, numberOfTickets);
            
            // Envoyer l'email avec le billet
            try {
                emailService.sendReservationConfirmation(reservation);
                redirectAttributes.addFlashAttribute("success", "Réservation confirmée ! Un email avec votre billet a été envoyé à " + user.getEmail());
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("warning", "Réservation confirmée mais l'envoi d'email a échoué. Référence: " + reservation.getBookingReference());
            }
            
            return "redirect:/reservations/my";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/events/" + eventId;
        }
    }
    
     @GetMapping("/my")
    public String listMyReservations(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "5") int size,
                                     @RequestParam(required = false) String status,
                                     @RequestParam(required = false) String search,
                                     Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User user = userService.getUserByEmail(auth.getName());
        model.addAttribute("currentUser", user);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Reservation> reservationsPage = reservationService.searchReservationsByUser(user.getId(), status, search, pageable);
        
        model.addAttribute("reservations", reservationsPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", reservationsPage.getTotalPages());
        model.addAttribute("totalItems", reservationsPage.getTotalElements());
        model.addAttribute("pageSize", size);
        model.addAttribute("status", status);
        model.addAttribute("search", search);
        
        return "my-reservations";
    }
    
    @GetMapping("/cancel/{id}")
    public String cancelReservation(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            reservationService.cancelReservation(id);
            redirectAttributes.addFlashAttribute("success", "Réservation annulée !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reservations/my";
    }
    
    @GetMapping("/ticket/{id}")
    public String showTicket(@PathVariable Long id, Model model) {
        Reservation reservation = reservationService.getReservationById(id);
        
        String qrContent = String.format(
            "========================================\n" +
            "          BILLET ÉVÉNEMENT\n" +
            "========================================\n" +
            "Référence : %s\n" +
            "Événement : %s\n" +
            "Date      : %s\n" +
            "Lieu      : %s\n" +
            "Places    : %d\n" +
            "Total     : %.2f €\n" +
            "========================================\n" +
            "Client    : %s %s\n" +
            "Email     : %s\n" +
            "========================================\n" +
            "Présentez ce billet à l'entrée\n" +
            "========================================",
            reservation.getBookingReference(),
            reservation.getEvent().getTitle(),
            reservation.getEvent().getStartDate(),
            reservation.getEvent().getLocation(),
            reservation.getNumberOfTickets(),
            reservation.getTotalPrice(),
            reservation.getUser().getFirstName(),
            reservation.getUser().getLastName(),
            reservation.getUser().getEmail()
        );
        
        try {
            String qrCodeBase64 = qrCodeService.generateQRCodeBase64(qrContent, 250, 250);
            model.addAttribute("qrCode", qrCodeBase64);
        } catch (Exception e) {
            model.addAttribute("qrCode", null);
        }
        
        model.addAttribute("reservation", reservation);
        return "ticket";
    }
}