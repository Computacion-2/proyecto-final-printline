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

    @Query("SELECT CASE WHEN COUNT(ur) > 0 THEN true ELSE false END " +
            "FROM UserRole ur WHERE ur.user.id = :userId AND ur.role.name = :roleName AND ur.isActive = true")
    boolean hasRole(@Param("userId") Long userId, @Param("roleName") String roleName);

    boolean existsByEmail(String email);
}