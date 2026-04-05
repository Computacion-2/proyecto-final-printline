package com.icesi.activity.service.impl;

import com.icesi.activity.model.Role;
import com.icesi.activity.model.SystemPermission;
import com.icesi.activity.model.RolePermission;
import com.icesi.activity.repository.RoleRepository;
import com.icesi.activity.repository.SystemPermissionRepository;
import com.icesi.activity.repository.RolePermissionRepository;
import com.icesi.activity.service.IRoleService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements IRoleService {

    private final RoleRepository roleRepository;
    private final SystemPermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;

    @Override
    @Transactional
    public Role createRole(Role role, List<Long> permissionIds) {
        // Validar que tenga al menos un permiso (EVITAR ROLES SIN PERMISOS)
        if (permissionIds == null || permissionIds.isEmpty()) {
            throw new RuntimeException("El rol debe tener al menos un permiso");
        }

        // Verificar que el nombre no exista
        if (roleRepository.findByName(role.getName()).isPresent()) {
            throw new RuntimeException("Ya existe un rol con el nombre: " + role.getName());
        }

        // Guardar rol
        role.setActive(true);
        Role savedRole = roleRepository.save(role);

        // Asignar permisos
        for (Long permissionId : permissionIds) {
            SystemPermission permission = permissionRepository.findById(permissionId)
                    .orElseThrow(() -> new RuntimeException("Permiso no encontrado: " + permissionId));

            RolePermission rolePermission = new RolePermission();
            rolePermission.setId(new RolePermission.RolePermissionId(savedRole.getId(), permission.getId()));
            rolePermission.setRole(savedRole);
            rolePermission.setPermission(permission);
            rolePermissionRepository.save(rolePermission);
        }

        return savedRole;
    }

    @Override
    @Transactional
    public Role updateRole(Long id, Role roleDetails) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));

        role.setDescription(roleDetails.getDescription());

        return roleRepository.save(role);
    }

    @Override
    public Optional<Role> getRoleById(Long id) {
        return roleRepository.findById(id);
    }

    @Override
    public Optional<Role> getRoleByName(String name) {
        return roleRepository.findByName(name);
    }

    @Override
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    public List<Role> getActiveRoles() {
        return roleRepository.findAll().stream()
                .filter(Role::getActive)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deactivateRole(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
        role.setActive(false);
        roleRepository.save(role);
    }

    @Override
    @Transactional
    public void deleteRolePermanently(Long id) {
        roleRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Role addPermissionToRole(Long roleId, Long permissionId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado"));

        SystemPermission permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new RuntimeException("Permiso no encontrado"));

        RolePermission.RolePermissionId id = new RolePermission.RolePermissionId(roleId, permissionId);

        if (!rolePermissionRepository.existsById(id)) {
            RolePermission rolePermission = new RolePermission();
            rolePermission.setId(id);
            rolePermission.setRole(role);
            rolePermission.setPermission(permission);
            rolePermissionRepository.save(rolePermission);
        }

        return role;
    }

    @Override
    @Transactional
    public void removePermissionFromRole(Long roleId, Long permissionId) {
        // Metodo 1: Usar deleteById
        RolePermission.RolePermissionId id = new RolePermission.RolePermissionId(roleId, permissionId);

        if (rolePermissionRepository.existsById(id)) {
            rolePermissionRepository.deleteById(id);
            rolePermissionRepository.flush();
        } else {
            throw new RuntimeException("La asignación de permiso no existe");
        }

        // Verificar eliminación
        boolean exists = rolePermissionRepository.existsById(id);
        if (exists) {

            // Metodo 2: Usar delete nativo como respaldo
            rolePermissionRepository.deleteByRoleIdAndPermissionId(roleId, permissionId);
            rolePermissionRepository.flush();

            exists = rolePermissionRepository.existsById(id);
            if (exists) {
                throw new RuntimeException("No se pudo eliminar el permiso");
            }
        }

    }

    @Override
    public List<SystemPermission> getPermissionsByRole(Long roleId) {
        // Usar el metodo del repositorio que trae SOLO los permisos asignados
        List<SystemPermission> permissions = rolePermissionRepository.findPermissionsByRoleId(roleId);

        return permissions;
    }

    @Override
    public boolean hasPermissions(Long roleId) {
        return roleRepository.existsByRolePermissions_Role_Id(roleId);
    }
}