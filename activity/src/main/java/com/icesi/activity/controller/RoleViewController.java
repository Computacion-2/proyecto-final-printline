package com.icesi.activity.controller;

import com.icesi.activity.model.Role;
import com.icesi.activity.model.SystemPermission;
import com.icesi.activity.service.IPermissionService;
import com.icesi.activity.service.IRoleService;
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
@RequestMapping("/roles")
@RequiredArgsConstructor
public class RoleViewController {

    private final IRoleService roleService;
    private final IPermissionService permissionService;

    // ─── LIST ALL ROLES ───────────────────────────────────────────────────────
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String listRoles(Model model) {
        List<Role> roles = roleService.getAllRoles();
        model.addAttribute("roles", roles);
        model.addAttribute("newRole", new Role());
        addAuthAttributes(model);
        return "roles/list";
    }

    // ─── CREATE ROLE FORM ─────────────────────────────────────────────────────
    @GetMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String createRoleForm(Model model) {
        List<SystemPermission> allPermissions = permissionService.getAllPermissions();
        model.addAttribute("role", new Role());
        model.addAttribute("allPermissions", allPermissions);
        addAuthAttributes(model);
        return "roles/create";
    }

    // ─── CREATE ROLE POST ─────────────────────────────────────────────────────
    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String createRole(@ModelAttribute("role") Role role,
                             @RequestParam(value = "permissionIds", required = false) List<Long> permissionIds,
                             RedirectAttributes ra, Model model) {
        if (permissionIds == null || permissionIds.isEmpty()) {
            model.addAttribute("error", "Debes seleccionar al menos un permiso");
            model.addAttribute("allPermissions", permissionService.getAllPermissions());
            addAuthAttributes(model);
            return "roles/create";
        }
        try {
            roleService.createRole(role, permissionIds);
            ra.addFlashAttribute("success", "Rol '" + role.getName() + "' creado correctamente");
            return "redirect:/roles";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("allPermissions", permissionService.getAllPermissions());
            addAuthAttributes(model);
            return "roles/create";
        }
    }

    // ─── VIEW ROLE DETAIL / MANAGE PERMISSIONS ────────────────────────────────
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String viewRole(@PathVariable Long id, Model model, RedirectAttributes ra) {

        return roleService.getRoleById(id).map(role -> {
            List<SystemPermission> allPermissions = permissionService.getAllPermissions();
            List<SystemPermission> rolePermissions = roleService.getPermissionsByRole(id);

            // Crear un set de IDs de permisos asignados para fácil comparación
            java.util.Set<Long> assignedPermissionIds = rolePermissions.stream()
                    .map(SystemPermission::getId)
                    .collect(java.util.stream.Collectors.toSet());

            model.addAttribute("role", role);
            model.addAttribute("allPermissions", allPermissions);
            model.addAttribute("rolePermissions", rolePermissions);
            model.addAttribute("assignedPermissionIds", assignedPermissionIds); // Nuevo atributo
            addAuthAttributes(model);
            return "roles/detail";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Rol no encontrado");
            return "redirect:/roles";
        });
    }

    // ─── ADD PERMISSION TO ROLE ───────────────────────────────────────────────
    @PostMapping("/{roleId}/permissions/{permissionId}/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addPermission(@PathVariable Long roleId, @PathVariable Long permissionId,
                                RedirectAttributes ra) {
        try {
            roleService.addPermissionToRole(roleId, permissionId);
            ra.addFlashAttribute("success", "Permiso agregado al rol");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/roles/" + roleId;
    }

    // ─── REMOVE PERMISSION FROM ROLE ──────────────────────────────────────────
    @PostMapping("/{roleId}/permissions/{permissionId}/remove")
    @PreAuthorize("hasRole('ADMIN')")
    public String removePermission(@PathVariable Long roleId, @PathVariable Long permissionId,
                                   RedirectAttributes ra) {
        try {
            roleService.removePermissionFromRole(roleId, permissionId);
            ra.addFlashAttribute("success", "Permiso eliminado del rol");

            // Forzar una redirección limpia
            return "redirect:/roles/" + roleId;
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/roles/" + roleId;
        }
    }

    // ─── DEACTIVATE ROLE ──────────────────────────────────────────────────────
    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public String deactivateRole(@PathVariable Long id, RedirectAttributes ra) {
        try {
            roleService.deactivateRole(id);
            ra.addFlashAttribute("success", "Rol desactivado correctamente");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/roles";
    }

    // ─── HELPER ───────────────────────────────────────────────────────────────
    private void addAuthAttributes(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        model.addAttribute("currentUser", auth.getName());
        model.addAttribute("isAdmin", auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }
}