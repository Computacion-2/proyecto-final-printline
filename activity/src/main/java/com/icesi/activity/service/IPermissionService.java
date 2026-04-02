package com.icesi.activity.service;

import com.icesi.activity.model.SystemPermission;
import java.util.List;
import java.util.Optional;

public interface IPermissionService {

    SystemPermission createPermission(SystemPermission permission);

    SystemPermission updatePermission(Long id, SystemPermission permission);

    Optional<SystemPermission> getPermissionById(Long id);

    Optional<SystemPermission> getPermissionByName(String name);

    List<SystemPermission> getAllPermissions();

    List<SystemPermission> getPermissionsByResource(String resource);

    List<SystemPermission> getPermissionsByAction(String action);

    void deletePermission(Long id);
}