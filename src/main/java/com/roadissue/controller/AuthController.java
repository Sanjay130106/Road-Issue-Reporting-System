package com.roadissue.controller;

import com.roadissue.dto.RegistrationRequest;
import com.roadissue.service.AuthService;
import com.roadissue.service.DuplicateUsernameException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/** Serves the login and registration pages; Spring Security processes login/logout posts. */
@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginPage(Authentication authentication, Model model) {
        boolean authenticated = authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
        model.addAttribute("authenticated", authenticated);
        return "login";
    }

    @GetMapping("/register")
    public String registrationPage(Model model) {
        model.addAttribute("registrationRequest", new RegistrationRequest());
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @ModelAttribute("registrationRequest") RegistrationRequest request,
            Model model) {
        try {
            authService.register(request.getUsername(), request.getPassword());
            return "redirect:/login?registered";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", exception.getMessage());
            return "register";
        } catch (DuplicateUsernameException exception) {
            model.addAttribute("errorMessage", exception.getMessage());
            return "register";
        } catch (DataIntegrityViolationException exception) {
            model.addAttribute("errorMessage", "Registration could not be completed. Please choose another username.");
            return "register";
        }
    }
}
