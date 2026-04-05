package com.icesi.activity.repository;

import com.icesi.activity.model.RolePermission;
import com.icesi.activity.model.RolePermission.RolePermissionId;
import com.icesi.activity.model.SystemPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermission, RolePermissionId> {

    @Query("SELECT rp.permission FROM RolePermission rp WHERE rp.id.roleId = :roleId")
    List<SystemPermission> findPermissionsByRoleId(@Param("roleId") Long roleId);

    List<RolePermission> findByIdRoleId(Long roleId);

    // Metodo explícito para eliminar
    @Modifying
    @Query("DELETE FROM RolePermission rp WHERE rp.id.roleId = :roleId AND rp.id.permissionId = :permissionId")
    void deleteByRoleIdAndPermissionId(@Param("roleId") Long roleId, @Param("permissionId") Long permissionId);

}