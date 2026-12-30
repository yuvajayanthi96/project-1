package com.mivorashop.dao;

import com.mivorashop.entity.User;
import com.mivorashop.entity.UserRole;
import com.mivorashop.entity.UserProfile;
import com.mivorashop.util.HibernateUtil;
import java.util.Date;
import java.util.List;
import org.hibernate.Hibernate;

public class UserDAO {

    public User save(User user) {
        return HibernateUtil.executeInTransaction(session -> {
            session.persist(user);
            return user;
        });
    }

    public User findById(Long id) {
        return HibernateUtil.executeReadOnly(session -> session.get(User.class, id));
    }

    public User findByIdWithProfile(Long id) {
        return HibernateUtil.executeReadOnly(session -> {
            User user = session.get(User.class, id);
            if (user != null && user.getProfile() != null) {
                Hibernate.initialize(user.getProfile());
            }
            return user;
        });
    }

    public User findByEmail(String email) {
        String normalized = User.normalizeEmail(email);
        return HibernateUtil.executeReadOnly(session ->
                session.createNamedQuery("User.findByEmail", User.class)
                        .setParameter("email", normalized)
                        .uniqueResult()
        );
    }

    public List<User> findByRole(UserRole role) {
        return HibernateUtil.executeReadOnly(session ->
                session.createNamedQuery("User.findByRole", User.class)
                        .setParameter("role", role)
                        .list()
        );
    }

    public List<User> findAll() {
        return HibernateUtil.executeReadOnly(session ->
                session.createSelectionQuery("SELECT u FROM User u ORDER BY u.id ASC", User.class).list()
        );
    }

    public User updateProfile(Long userId, String name, String email, UserRole role,
                              String phone, String address, String city, String state,
                              String postalCode) {
        return HibernateUtil.executeInTransaction(session -> {
            User user = session.get(User.class, userId);
            if (user == null) {
                return null;
            }
            user.setName(name);
            user.setEmail(email);
            user.setRole(role);
            if (user.getProfile() == null) {
                user.attachProfile(new UserProfile());
            }
            UserProfile profile = user.getProfile();
            profile.setPhone(phone);
            profile.setAddress(address);
            profile.setCity(city);
            profile.setState(state);
            profile.setPincode(postalCode);
            return user;
        });
    }

    public User update(User user) {
        return HibernateUtil.executeInTransaction(session -> session.merge(user));
    }

    public void updateLastLogin(Long userId) {
        HibernateUtil.runInTransaction(session -> {
            User user = session.get(User.class, userId);
            if (user != null) {
                user.setLastLoginAt(new Date());
                // Hibernate dirty checking flushes this UPDATE automatically at commit.
            }
        });
    }

    public boolean deleteById(Long id) {
        return HibernateUtil.executeInTransaction(session -> {
            User user = session.get(User.class, id);
            if (user == null) {
                return false;
            }
            session.remove(user);
            return true;
        });
    }
}
