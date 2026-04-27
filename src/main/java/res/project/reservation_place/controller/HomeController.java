package res.project.reservation_place.controller;

import res.project.reservation_place.service.EventService;
import res.project.reservation_place.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import res.project.reservation_place.model.User;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;

@Controller
public class HomeController {
    
    @Autowired
    private EventService eventService;

     @Autowired
    private UserService userService;
    
   @GetMapping("/")
public String home(Model model) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
        try {
            User user = userService.getUserByEmail(auth.getName());
            model.addAttribute("currentUser", user);
        } catch (Exception e) {
            model.addAttribute("currentUser", null);
        }
    } else {
        model.addAttribute("currentUser", null);
    }
    
    // Récupère uniquement les 3 derniers événements publiés
    model.addAttribute("events", eventService.getTop3RecentPublishedEvents());
    
    return "index";
}
    
    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }
}