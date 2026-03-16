package com.icesi.activity.service;

import com.icesi.activity.model.User;
import java.util.List;
import java.util.Optional;

public interface IUserService {

    User createUser(User user, String roleName);

    User updateUser(Long id, User user);

    Optional<User> getUserById(Long id);

    Optional<User> getUserByEmail(String email);

    List<User> getAllUsers();

    void deactivateUser(Long id);

    User assignRoleToUser(Long userId, Long roleId);

    void removeRoleFromUser(Long userId, Long roleId);

    boolean hasRole(Long userId, String roleName);
}