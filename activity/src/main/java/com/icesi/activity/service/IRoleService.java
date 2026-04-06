package com.icesi.activity.service;

import com.icesi.activity.model.Role;
import com.icesi.activity.model.SystemPermission;
import java.util.List;
import java.util.Optional;

public interface IRoleService {

    Role createRole(Role role, List<Long> permissionIds);

    Role updateRole(Long id, Role role);

    Optional<Role> getRoleById(Long id);

    Optional<Role> getRoleByName(String name);

    List<Role> getAllRoles();

    List<Role> getActiveRoles();

    void deactivateRole(Long id);

    void deleteRolePermanently(Long id);

    Role addPermissionToRole(Long roleId, Long permissionId);

    void removePermissionFromRole(Long roleId, Long permissionId);

    List<SystemPermission> getPermissionsByRole(Long roleId);

    boolean hasPermissions(Long roleId);
}