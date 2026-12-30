package com.mivorashop.dao;

import com.mivorashop.entity.Category;
import com.mivorashop.util.HibernateUtil;
import java.util.List;

public class CategoryDAO {

    public Category save(Category category) {
        return HibernateUtil.executeInTransaction(session -> {
            session.persist(category);
            return category;
        });
    }

    public Category findById(Long id) {
        return HibernateUtil.executeReadOnly(session -> session.get(Category.class, id));
    }

    public Category findByName(String name) {
        return HibernateUtil.executeReadOnly(session ->
                session.createSelectionQuery(
                                "SELECT c FROM Category c WHERE LOWER(c.name) = LOWER(:name)", Category.class)
                        .setParameter("name", name.trim())
                        .uniqueResult()
        );
    }

    public List<Category> findAll() {
        return HibernateUtil.executeReadOnly(session ->
                session.createSelectionQuery("SELECT c FROM Category c ORDER BY c.name ASC", Category.class).list()
        );
    }

    public Category update(Category category) {
        return HibernateUtil.executeInTransaction(session -> session.merge(category));
    }

    public boolean deleteById(Long id) {
        return HibernateUtil.executeInTransaction(session -> {
            Category category = session.get(Category.class, id);
            if (category == null) {
                return false;
            }
            session.remove(category);
            return true;
        });
    }
}
