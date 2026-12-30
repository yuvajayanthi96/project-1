package com.mivorashop.service;

import com.mivorashop.dao.UserDAO;
import com.mivorashop.entity.User;
import com.mivorashop.entity.UserProfile;
import com.mivorashop.entity.UserRole;
import com.mivorashop.util.PasswordUtil;
import java.util.List;

public class UserService {

    private final UserDAO userDAO = new UserDAO();

    public User registerUser(String name, String email, String rawPassword,
                             String confirmPassword, UserRole role, UserProfile profile) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Full name is required");
        }
        String normalizedEmail = User.normalizeEmail(email);
        if (normalizedEmail == null || !normalizedEmail.contains("@")) {
            throw new IllegalArgumentException("A valid email address is required");
        }
        if (rawPassword == null || rawPassword.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
        if (confirmPassword != null && !rawPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Password and confirmPassword do not match");
        }
        if (userDAO.findByEmail(normalizedEmail) != null) {
            throw new IllegalStateException("Email is already registered: " + normalizedEmail);
        }

        User user = new User(name.trim(), normalizedEmail, PasswordUtil.hashPassword(rawPassword), role);
        user.setConfirmPassword(confirmPassword); // @Transient — never persisted
        if (profile != null) {
            user.attachProfile(profile); // @OneToOne with CascadeType.ALL
        }
        return userDAO.save(user);
    }

    public User authenticate(String email, String rawPassword) {
        if (email == null || rawPassword == null) {
            return null;
        }
        User user = userDAO.findByEmail(email);
        if (user == null || !PasswordUtil.verifyPassword(rawPassword, user.getPassword())) {
            return null;
        }
        userDAO.updateLastLogin(user.getId());
        return userDAO.findByIdWithProfile(user.getId());
    }

    public List<User> listUsersByRole(UserRole role) {
        return userDAO.findByRole(role);
    }

    public User getUserWithProfile(Long userId) {
        return userDAO.findByIdWithProfile(userId);
    }

    public boolean deleteUser(Long userId) {
        return userDAO.deleteById(userId);
    }

    public List<User> listAllUsers() {
        return userDAO.findAll();
    }

    public User updateUser(Long userId, String name, String email, UserRole role,
                           String phone, String address, String city, String state,
                           String postalCode) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Full name is required");
        if (email == null || !email.contains("@")) throw new IllegalArgumentException("A valid email is required");
        User existing = userDAO.findByEmail(email);
        if (existing != null && !existing.getId().equals(userId)) {
            throw new IllegalStateException("Email is already used by another customer");
        }
        return userDAO.updateProfile(userId, name.trim(), User.normalizeEmail(email), role,
                phone, address, city, state, postalCode);
    }
}
