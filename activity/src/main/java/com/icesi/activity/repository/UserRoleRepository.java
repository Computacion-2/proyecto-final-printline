package com.icesi.activity.repository;

import com.icesi.activity.model.UserRole;
import com.icesi.activity.model.UserRole.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {

    List<UserRole> findByUserIdAndIsActiveTrue(Long userId);

    List<UserRole> findByRoleId(Long roleId);
}