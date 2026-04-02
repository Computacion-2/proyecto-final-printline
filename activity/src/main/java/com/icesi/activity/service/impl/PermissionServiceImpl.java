package com.icesi.activity.service.impl;

import com.icesi.activity.model.SystemPermission;
import com.icesi.activity.repository.SystemPermissionRepository;
import com.icesi.activity.service.IPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements IPermissionService {

    private final SystemPermissionRepository permissionRepository;

    @Override
    @Transactional
    public SystemPermission createPermission(SystemPermission permission) {
        // Verificar que el nombre no exista
        if (permissionRepository.findByPermissionName(permission.getPermissionName()).isPresent()) {
            throw new RuntimeException("Ya existe un permiso con el nombre: " + permission.getPermissionName());
        }

        return permissionRepository.save(permission);
    }

    @Override
    @Transactional
    public SystemPermission updatePermission(Long id, SystemPermission permissionDetails) {
        SystemPermission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Permiso no encontrado"));

        permission.setDescriptionText(permissionDetails.getDescriptionText());

        return permissionRepository.save(permission);
    }

    @Override
    public Optional<SystemPermission> getPermissionById(Long id) {
        return permissionRepository.findById(id);
    }

    @Override
    public Optional<SystemPermission> getPermissionByName(String name) {
        return permissionRepository.findByPermissionName(name);
    }

    @Override
    public List<SystemPermission> getAllPermissions() {
        return permissionRepository.findAll();
    }

    @Override
    public List<SystemPermission> getPermissionsByResource(String resource) {
        return permissionRepository.findAll().stream()
                .filter(p -> p.getResourceName().equals(resource))
                .collect(Collectors.toList());
    }

    @Override
    public List<SystemPermission> getPermissionsByAction(String action) {
        return permissionRepository.findAll().stream()
                .filter(p -> p.getActionName().equals(action))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deletePermission(Long id) {
        permissionRepository.deleteById(id);
    }
}