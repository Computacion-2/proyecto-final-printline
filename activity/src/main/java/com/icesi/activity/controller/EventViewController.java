package com.icesi.activity.controller;

import com.icesi.activity.model.Event;
import com.icesi.activity.security.CustomUserDetails;
import com.icesi.activity.service.IEventService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/events")
@RequiredArgsConstructor
public class EventViewController {

    private final IEventService eventService;

    // ── LIST ──────────────────────────────────────────────────────────────────
    @GetMapping
    public String list(Model model,
                       @RequestParam(required = false) String type,
                       @RequestParam(required = false, defaultValue = "upcoming") String view) {

        var events = (type != null && !type.isBlank())
                ? eventService.findByType(type)
                : (view.equals("all") ? eventService.findAll() : eventService.findUpcoming());

        Long uid = getCurrentUserId();
        model.addAttribute("events",       events);
        model.addAttribute("selectedType", type);
        model.addAttribute("view",         view);
        model.addAttribute("myEvents",     eventService.findRegisteredByUser(uid));
        addAuthAttributes(model);
        return "events/list";
    }

    // ── DETAIL ────────────────────────────────────────────────────────────────
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return eventService.findById(id).map(event -> {
            Long uid = getCurrentUserId();
            model.addAttribute("event",        event);
            model.addAttribute("registrations",eventService.getRegistrations(id));
            model.addAttribute("isRegistered", eventService.isRegistered(id, uid));
            addAuthAttributes(model);
            return "events/detail";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Evento no encontrado");
            return "redirect:/events";
        });
    }

    // ── CREATE FORM ───────────────────────────────────────────────────────────
    @GetMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public String createForm(Model model) {
        model.addAttribute("event", new Event());
        addAuthAttributes(model);
        return "events/form";
    }

    // ── CREATE POST ───────────────────────────────────────────────────────────
    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public String create(@ModelAttribute("event") Event event,
                         RedirectAttributes ra, Model model) {
        try {
            Event saved = eventService.create(event, getCurrentUserId());
            ra.addFlashAttribute("success", "Evento '" + saved.getEventName() + "' creado correctamente");
            return "redirect:/events/" + saved.getId();
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            addAuthAttributes(model);
            return "events/form";
        }
    }

    // ── EDIT FORM ─────────────────────────────────────────────────────────────
    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return eventService.findById(id).map(event -> {
            model.addAttribute("event", event);
            addAuthAttributes(model);
            return "events/form";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Evento no encontrado");
            return "redirect:/events";
        });
    }

    // ── EDIT POST ─────────────────────────────────────────────────────────────
    @PostMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public String edit(@PathVariable Long id,
                       @ModelAttribute("event") Event event,
                       RedirectAttributes ra, Model model) {
        try {
            eventService.update(id, event);
            ra.addFlashAttribute("success", "Evento actualizado correctamente");
            return "redirect:/events/" + id;
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            addAuthAttributes(model);
            return "events/form";
        }
    }

    // ── DELETE ────────────────────────────────────────────────────────────────
    @PostMapping("/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            eventService.delete(id);
            ra.addFlashAttribute("success", "Evento cancelado correctamente");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/events";
    }

    // ── REGISTER ──────────────────────────────────────────────────────────────
    @PostMapping("/{id}/register")
    public String register(@PathVariable Long id, RedirectAttributes ra) {
        try {
            eventService.register(id, getCurrentUserId());
            ra.addFlashAttribute("success", "Te has registrado al evento correctamente");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/events/" + id;
    }

    // ── CANCEL REGISTRATION ───────────────────────────────────────────────────
    @PostMapping("/{id}/cancel-registration")
    public String cancelRegistration(@PathVariable Long id, RedirectAttributes ra) {
        try {
            eventService.cancelRegistration(id, getCurrentUserId());
            ra.addFlashAttribute("success", "Registro cancelado");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/events/" + id;
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────
    private void addAuthAttributes(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        model.addAttribute("currentUser", auth.getName());
        model.addAttribute("isAdmin",   auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        model.addAttribute("isTrainer", auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_TRAINER")));
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth.getPrincipal() instanceof CustomUserDetails ud) return ud.getId();
        throw new RuntimeException("Usuario no autenticado");
    }
}