package res.project.reservation_place.controller;

import res.project.reservation_place.model.User;
import res.project.reservation_place.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.core.Authentication;

@Controller
@RequestMapping("/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @GetMapping("/profile/{id}")
    public String showProfileById(@PathVariable Long id, Model model) {
        User user = userService.getUserById(id);
        model.addAttribute("user", user);
        return "profile";
    }
    
    @GetMapping("/list")
    public String listUsers(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
        User user = userService.getUserByEmail(auth.getName());
        model.addAttribute("currentUser", user);
    }
        model.addAttribute("users", userService.getAllUsers());
        return "user-list";
    }
    
    @GetMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("success", "Utilisateur supprimé avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/users/list";
    }
    
    @PostMapping("/update/{id}")
    public String updateUser(@PathVariable Long id, 
                             @RequestParam String firstName,
                             @RequestParam String lastName,
                             @RequestParam String email,
                             @RequestParam(required = false) String oldPassword,
                             @RequestParam(required = false) String newPassword,
                             @RequestParam(required = false) String confirmPassword,
                             RedirectAttributes redirectAttributes) {
        try {
            User user = userService.getUserById(id);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setEmail(email);
            
            // Vérifier et changer le mot de passe
            if (oldPassword != null && !oldPassword.isEmpty() && 
                newPassword != null && !newPassword.isEmpty() && 
                confirmPassword != null && !confirmPassword.isEmpty()) {
                
                // Vérifier l'ancien mot de passe
                if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
                    redirectAttributes.addFlashAttribute("error", "Ancien mot de passe incorrect");
                    return "redirect:/users/profile/" + id;
                }
                
                // Vérifier que les nouveaux mots de passe correspondent
                if (!newPassword.equals(confirmPassword)) {
                    redirectAttributes.addFlashAttribute("error", "Les nouveaux mots de passe ne correspondent pas");
                    return "redirect:/users/profile/" + id;
                }
                
                // Vérifier la longueur du nouveau mot de passe
                if (newPassword.length() < 4) {
                    redirectAttributes.addFlashAttribute("error", "Le mot de passe doit contenir au moins 4 caractères");
                    return "redirect:/users/profile/" + id;
                }
                
                // Changer le mot de passe
                user.setPassword(passwordEncoder.encode(newPassword));
            }
            
            userService.updateUser(id, user);
            redirectAttributes.addFlashAttribute("success", "Profil mis à jour avec succès !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/users/profile/" + id;
    }
}