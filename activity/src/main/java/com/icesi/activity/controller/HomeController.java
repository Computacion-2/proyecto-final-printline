package com.icesi.activity.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String root() {
        return "redirect:/home";
    }

    @GetMapping("/home")
    public String home(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        model.addAttribute("username", username);
        model.addAttribute("isAuthenticated", auth.isAuthenticated());

        // Verificar roles del usuario
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(granted -> granted.getAuthority().equals("ROLE_ADMIN"));
        boolean isTrainer = auth.getAuthorities().stream()
                .anyMatch(granted -> granted.getAuthority().equals("ROLE_TRAINER"));

        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("isTrainer", isTrainer);

        return "home";
    }
}