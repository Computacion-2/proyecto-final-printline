package com.icesi.activity.controller;

import com.icesi.activity.model.Routine;
import com.icesi.activity.model.RoutineDetail;
import com.icesi.activity.security.CustomUserDetails;
import com.icesi.activity.service.IExerciseService;
import com.icesi.activity.service.IRoutineService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/routines")
@RequiredArgsConstructor
public class RoutineViewController {

    private final IRoutineService   routineService;
    private final IExerciseService  exerciseService;

    // ── LIST ──────────────────────────────────────────────────────────────────
    @GetMapping
    public String list(Model model) {
        Long uid = getCurrentUserId();
        boolean isTrainerOrAdmin = isTrainerOrAdmin();

        model.addAttribute("myRoutines",   routineService.findActiveByOwner(uid));
        model.addAttribute("templates",    routineService.findTemplates());
        model.addAttribute("canManage",    isTrainerOrAdmin);
        addAuthAttributes(model);
        return "routines/list";
    }

    // ── DETAIL ────────────────────────────────────────────────────────────────
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return routineService.findById(id).map(routine -> {
            model.addAttribute("routine",  routine);
            model.addAttribute("details",  routineService.getDetails(id));
            model.addAttribute("exercises",exerciseService.findActive());
            addAuthAttributes(model);
            return "routines/detail";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Rutina no encontrada");
            return "redirect:/routines";
        });
    }

    // ── CREATE FORM ───────────────────────────────────────────────────────────
    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("routine", new Routine());
        addAuthAttributes(model);
        return "routines/form";
    }

    // ── CREATE POST ───────────────────────────────────────────────────────────
    @PostMapping("/create")
    public String create(@ModelAttribute("routine") Routine routine,
                         RedirectAttributes ra, Model model) {
        try {
            // Solo trainer/admin pueden crear plantillas
            if (!isTrainerOrAdmin()) routine.setIsTemplate(false);
            Routine saved = routineService.create(routine, getCurrentUserId());
            ra.addFlashAttribute("success", "Rutina '" + saved.getRoutineName() + "' creada correctamente");
            return "redirect:/routines/" + saved.getId();
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            addAuthAttributes(model);
            return "routines/form";
        }
    }

    // ── EDIT FORM ─────────────────────────────────────────────────────────────
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return routineService.findById(id).map(r -> {
            model.addAttribute("routine", r);
            addAuthAttributes(model);
            return "routines/form";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Rutina no encontrada");
            return "redirect:/routines";
        });
    }

    // ── EDIT POST ─────────────────────────────────────────────────────────────
    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id,
                       @ModelAttribute("routine") Routine routine,
                       RedirectAttributes ra, Model model) {
        try {
            routineService.update(id, routine);
            ra.addFlashAttribute("success", "Rutina actualizada correctamente");
            return "redirect:/routines/" + id;
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            addAuthAttributes(model);
            return "routines/form";
        }
    }

    // ── DELETE ────────────────────────────────────────────────────────────────
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            routineService.delete(id);
            ra.addFlashAttribute("success", "Rutina eliminada correctamente");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/routines";
    }

    // ── ADD EXERCISE TO ROUTINE ───────────────────────────────────────────────
    @PostMapping("/{id}/exercises/add")
    public String addExercise(@PathVariable Long id,
                              @ModelAttribute RoutineDetail detail,
                              RedirectAttributes ra) {
        try {
            routineService.addExercise(id, detail);
            ra.addFlashAttribute("success", "Ejercicio agregado a la rutina");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/routines/" + id;
    }

    // ── REMOVE EXERCISE FROM ROUTINE ──────────────────────────────────────────
    @PostMapping("/{routineId}/exercises/{detailId}/remove")
    public String removeExercise(@PathVariable Long routineId,
                                 @PathVariable Long detailId,
                                 RedirectAttributes ra) {
        try {
            routineService.removeExercise(detailId);
            ra.addFlashAttribute("success", "Ejercicio eliminado de la rutina");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/routines/" + routineId;
    }

    // ── ADOPT TEMPLATE ────────────────────────────────────────────────────────
    @PostMapping("/{templateId}/adopt")
    public String adoptTemplate(@PathVariable Long templateId, RedirectAttributes ra) {
        try {
            Routine copy = routineService.adoptTemplate(templateId, getCurrentUserId());
            ra.addFlashAttribute("success", "Plantilla adoptada como tu rutina");
            return "redirect:/routines/" + copy.getId();
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/routines";
        }
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────
    private void addAuthAttributes(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        model.addAttribute("currentUser", auth.getName());
        model.addAttribute("isAdmin",   auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        model.addAttribute("isTrainer", auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_TRAINER")));
        model.addAttribute("canManage", isTrainerOrAdmin());
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth.getPrincipal() instanceof CustomUserDetails ud) return ud.getId();
        throw new RuntimeException("Usuario no autenticado");
    }

    private boolean isTrainerOrAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_TRAINER"));
    }
}