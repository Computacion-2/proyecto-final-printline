package com.icesi.activity.controller;

import com.icesi.activity.model.Role;
import com.icesi.activity.model.User;
import com.icesi.activity.service.IRoleService;
import com.icesi.activity.service.IUserService;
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
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserViewController {

    private final IUserService userService;
    private final IRoleService roleService;

    // ─── LIST ALL USERS ───────────────────────────────────────────────────────
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    public String listUsers(Model model) {
        List<User> users = userService.getAllUsers();

        // Calcular estadísticas
        long totalUsers = users.size();
        long activeUsers = users.stream().filter(User::getActive).count();
        long inactiveUsers = totalUsers - activeUsers;

        model.addAttribute("users", users);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("activeUsers", activeUsers);
        model.addAttribute("inactiveUsers", inactiveUsers);
        addAuthAttributes(model);

        return "users/list";
    }

    // ─── VIEW SINGLE USER ─────────────────────────────────────────────────────
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRAINER')")
    public String viewUser(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return userService.getUserById(id).map(user -> {
            List<Role> allRoles = roleService.getActiveRoles();
            List<String> userRoleNames = userService.getUserRoles(id);
            model.addAttribute("user", user);
            model.addAttribute("allRoles", allRoles);
            model.addAttribute("userRoleNames", userRoleNames);
            addAuthAttributes(model);
            return "users/detail";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Usuario no encontrado");
            return "redirect:/users";
        });
    }

    // ─── ASSIGN ROLE TO USER ──────────────────────────────────────────────────
    @PostMapping("/{userId}/roles/{roleId}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public String assignRole(@PathVariable Long userId, @PathVariable Long roleId,
                             RedirectAttributes ra) {
        try {
            userService.assignRoleToUser(userId, roleId);
            ra.addFlashAttribute("success", "Rol asignado correctamente");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/users/" + userId;
    }

    // ─── REMOVE ROLE FROM USER ────────────────────────────────────────────────
    @PostMapping("/{userId}/roles/{roleId}/remove")
    @PreAuthorize("hasRole('ADMIN')")
    public String removeRole(@PathVariable Long userId, @PathVariable Long roleId,
                             RedirectAttributes ra) {
        try {
            userService.removeRoleFromUser(userId, roleId);
            ra.addFlashAttribute("success", "Rol eliminado correctamente");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/users/" + userId;
    }

    // ─── DEACTIVATE USER ──────────────────────────────────────────────────────
    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public String deactivateUser(@PathVariable Long id, RedirectAttributes ra) {
        try {
            userService.deactivateUser(id);
            ra.addFlashAttribute("success", "Usuario desactivado correctamente");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/users";
    }

    // ─── ACTIVATE USER ────────────────────────────────────────────────────────
    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public String activateUser(@PathVariable Long id, RedirectAttributes ra) {
        try {
            userService.activateUser(id);
            ra.addFlashAttribute("success", "Usuario activado correctamente");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/users";
    }

    // ─── HELPER ───────────────────────────────────────────────────────────────
    private void addAuthAttributes(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        model.addAttribute("currentUser", auth.getName());
        model.addAttribute("isAdmin", auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        model.addAttribute("isTrainer", auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TRAINER")));
    }
}