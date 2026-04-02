package com.icesi.activity.service;

import com.icesi.activity.model.User;
import java.util.List;
import java.util.Optional;

public interface IUserService {

    User createUser(User user, String roleName);

    User updateUser(Long id, User user);

    User updateUserPassword(Long id, String newPassword);

    Optional<User> getUserById(Long id);

    Optional<User> getUserByEmail(String email);

    List<User> getAllUsers();

    List<User> getUsersByRole(String roleName);

    List<User> getActiveUsers();

    void deactivateUser(Long id);

    void deleteUserPermanently(Long id);

    User activateUser(Long id);

    User assignRoleToUser(Long userId, Long roleId);

    void removeRoleFromUser(Long userId, Long roleId);

    List<String> getUserRoles(Long userId);

    boolean hasRole(Long userId, String roleName);
}