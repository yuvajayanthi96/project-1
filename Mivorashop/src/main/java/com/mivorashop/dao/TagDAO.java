package com.mivorashop.dao;

import com.mivorashop.entity.Tag;
import com.mivorashop.util.HibernateUtil;
import java.util.List;

public class TagDAO {

    public Tag save(Tag tag) {
        return HibernateUtil.executeInTransaction(session -> {
            session.persist(tag);
            return tag;
        });
    }

    public Tag findById(Long id) {
        return HibernateUtil.executeReadOnly(session -> session.get(Tag.class, id));
    }

    public Tag findByName(String name) {
        return HibernateUtil.executeReadOnly(session ->
                session.createSelectionQuery(
                                "SELECT t FROM Tag t WHERE LOWER(t.name) = LOWER(:name)", Tag.class)
                        .setParameter("name", name.trim())
                        .uniqueResult()
        );
    }

    public List<Tag> findAll() {
        return HibernateUtil.executeReadOnly(session ->
                session.createSelectionQuery("SELECT t FROM Tag t ORDER BY t.name ASC", Tag.class).list()
        );
    }

    public boolean deleteById(Long id) {
        return HibernateUtil.executeInTransaction(session -> {
            Tag tag = session.get(Tag.class, id);
            if (tag == null) {
                return false;
            }
            session.remove(tag);
            return true;
        });
    }
}
