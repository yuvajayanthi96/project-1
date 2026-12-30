package com.mivorashop.util;

import com.mivorashop.config.HibernateConfig;
import java.util.function.Consumer;
import java.util.function.Function;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * Thread-safe singleton manager for the Hibernate SessionFactory lifecycle.
 * Provides helper methods to ensure Sessions close cleanly and Transactions
 * roll back on any failure.
 */
public final class HibernateUtil {

    private static volatile SessionFactory sessionFactory;

    private HibernateUtil() {
    }

    public static SessionFactory getSessionFactory() {
        SessionFactory current = sessionFactory;
        if (current != null && !current.isClosed()) {
            return current;
        }
        synchronized (HibernateUtil.class) {
            current = sessionFactory;
            if (current == null || current.isClosed()) {
                try {
                    sessionFactory = HibernateConfig.buildConfiguration().buildSessionFactory();
                } catch (Throwable ex) {
                    String mode = HibernateConfig.getActiveMode();
                    throw new IllegalStateException(
                            "Failed to initialize Hibernate SessionFactory (mode=" + mode + "). "
                                    + "Check database status and credentials in src/main/resources/hibernate.cfg.xml "
                                    + "or pass MIVORA_DB_USER / MIVORA_DB_PASSWORD. "
                                    + "For standalone verification without MySQL, pass -Dmivora.db.mode=h2.",
                            ex
                    );
                }
            }
            return sessionFactory;
        }
    }

    public static <T> T executeInTransaction(Function<Session, T> action) {
        Session session = getSessionFactory().openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            T result = action.apply(session);
            transaction.commit();
            return result;
        } catch (RuntimeException e) {
            if (transaction != null && transaction.isActive()) {
                try {
                    transaction.rollback();
                } catch (RuntimeException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
            }
            throw e;
        } finally {
            session.close();
        }
    }

    public static void runInTransaction(Consumer<Session> action) {
        executeInTransaction(session -> {
            action.accept(session);
            return null;
        });
    }

    public static <T> T executeReadOnly(Function<Session, T> action) {
        try (Session session = getSessionFactory().openSession()) {
            return action.apply(session);
        }
    }

    public static void shutdown() {
        synchronized (HibernateUtil.class) {
            if (sessionFactory != null && !sessionFactory.isClosed()) {
                sessionFactory.close();
            }
            sessionFactory = null;
        }
    }
}
