package com.icesi.activity.repository;

import com.icesi.activity.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByUserRoles_User_IdAndUserRoles_Role_NameAndUserRoles_IsActiveTrue(Long userId, String roleName);

    boolean existsByEmail(String email);
}