package com.icesi.activity.repository;

import com.icesi.activity.model.RolePermission;
import com.icesi.activity.model.RolePermission.RolePermissionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermission, RolePermissionId> {
}