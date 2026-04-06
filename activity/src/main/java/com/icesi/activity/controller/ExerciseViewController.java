package com.icesi.activity.controller;

import com.icesi.activity.model.Exercise;
import com.icesi.activity.security.CustomUserDetails;
import com.icesi.activity.service.IExerciseService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/exercises")
@RequiredArgsConstructor
public class ExerciseViewController {

    private final IExerciseService exerciseService;

    // ── LIST ──────────────────────────────────────────────────────────────────
    @GetMapping
    public String list(Model model,
                       @RequestParam(required = false) String type,
                       @RequestParam(required = false, defaultValue = "all") String filter) {

        List<Exercise> exercises;
        if (type != null && !type.isBlank()) {
            exercises = exerciseService.findByType(type);
        } else {
            exercises = exerciseService.findActive();
        }

        model.addAttribute("exercises", exercises);
        model.addAttribute("selectedType", type);
        model.addAttribute("filter", filter);
        addAuthAttributes(model);
        return "exercises/list";
    }

    // ── DETAIL ────────────────────────────────────────────────────────────────
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return exerciseService.findById(id).map(ex -> {
            model.addAttribute("exercise", ex);
            addAuthAttributes(model);
            return "exercises/detail";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Ejercicio no encontrado");
            return "redirect:/exercises";
        });
    }

    // ── CREATE FORM ───────────────────────────────────────────────────────────
    @GetMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public String createForm(Model model) {
        model.addAttribute("exercise", new Exercise());
        addAuthAttributes(model);
        return "exercises/form";
    }

    // ── CREATE POST ───────────────────────────────────────────────────────────
    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public String create(@ModelAttribute("exercise") Exercise exercise,
                         RedirectAttributes ra, Model model) {
        try {
            Long userId = getCurrentUserId();
            // Solo ADMIN puede marcar como predefinido
            boolean isAdmin = isCurrentUserAdmin();
            if (!isAdmin) exercise.setIsPredefined(false);

            exerciseService.create(exercise, userId);
            ra.addFlashAttribute("success", "Ejercicio '" + exercise.getExerciseName() + "' creado correctamente");
            return "redirect:/exercises";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            addAuthAttributes(model);
            return "exercises/form";
        }
    }

    // ── EDIT FORM ─────────────────────────────────────────────────────────────
    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return exerciseService.findById(id).map(ex -> {
            model.addAttribute("exercise", ex);
            addAuthAttributes(model);
            return "exercises/form";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Ejercicio no encontrado");
            return "redirect:/exercises";
        });
    }

    // ── EDIT POST ─────────────────────────────────────────────────────────────
    @PostMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public String edit(@PathVariable Long id,
                       @ModelAttribute("exercise") Exercise exercise,
                       RedirectAttributes ra, Model model) {
        try {
            exerciseService.update(id, exercise);
            ra.addFlashAttribute("success", "Ejercicio actualizado correctamente");
            return "redirect:/exercises/" + id;
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            addAuthAttributes(model);
            return "exercises/form";
        }
    }

    // ── DELETE ────────────────────────────────────────────────────────────────
    @PostMapping("/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            exerciseService.delete(id);
            ra.addFlashAttribute("success", "Ejercicio desactivado correctamente");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/exercises";
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────
    private void addAuthAttributes(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        model.addAttribute("currentUser", auth.getName());
        model.addAttribute("isAdmin",   isCurrentUserAdmin());
        model.addAttribute("isTrainer", auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TRAINER")));
    }

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth.getPrincipal() instanceof CustomUserDetails ud) {
            return ud.getId();
        }
        throw new RuntimeException("No se pudo obtener el usuario autenticado");
    }

    private boolean isCurrentUserAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}