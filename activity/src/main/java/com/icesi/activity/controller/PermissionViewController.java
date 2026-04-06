package com.icesi.activity.controller;

import com.icesi.activity.model.SystemPermission;
import com.icesi.activity.service.IPermissionService;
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
@RequestMapping("/permissions")
@RequiredArgsConstructor
public class PermissionViewController {

    private final IPermissionService permissionService;

    // ─── LIST ALL PERMISSIONS ─────────────────────────────────────────────────
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String listPermissions(Model model) {
        List<SystemPermission> permissions = permissionService.getAllPermissions();
        model.addAttribute("permissions", permissions);
        model.addAttribute("newPermission", new SystemPermission());
        addAuthAttributes(model);
        return "permissions/list";
    }

    // ─── CREATE PERMISSION FORM ───────────────────────────────────────────────
    @GetMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String createForm(Model model) {
        model.addAttribute("permission", new SystemPermission());
        addAuthAttributes(model);
        return "permissions/create";
    }

    // ─── CREATE PERMISSION POST ───────────────────────────────────────────────
    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String createPermission(@ModelAttribute("permission") SystemPermission permission,
                                   RedirectAttributes ra, Model model) {
        try {
            permissionService.createPermission(permission);
            ra.addFlashAttribute("success", "Permiso '" + permission.getPermissionName() + "' creado correctamente");
            return "redirect:/permissions";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            addAuthAttributes(model);
            return "permissions/create";
        }
    }

    // ─── EDIT PERMISSION FORM ─────────────────────────────────────────────────
    @GetMapping("/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return permissionService.getPermissionById(id).map(permission -> {
            model.addAttribute("permission", permission);
            addAuthAttributes(model);
            return "permissions/edit";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Permiso no encontrado");
            return "redirect:/permissions";
        });
    }

    // ─── EDIT PERMISSION POST ─────────────────────────────────────────────────
    @PostMapping("/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String updatePermission(@PathVariable Long id,
                                   @ModelAttribute("permission") SystemPermission permission,
                                   RedirectAttributes ra, Model model) {
        try {
            permissionService.updatePermission(id, permission);
            ra.addFlashAttribute("success", "Permiso actualizado correctamente");
            return "redirect:/permissions";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            addAuthAttributes(model);
            return "permissions/edit";
        }
    }

    // ─── DELETE PERMISSION ────────────────────────────────────────────────────
    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deletePermission(@PathVariable Long id, RedirectAttributes ra) {
        try {
            permissionService.deletePermission(id);
            ra.addFlashAttribute("success", "Permiso eliminado correctamente");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", "No se puede eliminar: " + e.getMessage());
        }
        return "redirect:/permissions";
    }

    // ─── HELPER ───────────────────────────────────────────────────────────────
    private void addAuthAttributes(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        model.addAttribute("currentUser", auth.getName());
        model.addAttribute("isAdmin", true);
    }
}