package com.mivorashop.config;

import com.mivorashop.entity.Category;
import com.mivorashop.entity.Order;
import com.mivorashop.entity.OrderItem;
import com.mivorashop.entity.Product;
import com.mivorashop.entity.Tag;
import com.mivorashop.entity.User;
import com.mivorashop.entity.UserProfile;
import org.hibernate.cfg.Configuration;

/**
 * Builds the Hibernate Configuration from hibernate.cfg.xml.
 *
 * Defaults to MySQL.
 * Supports optional overrides via system properties or environment variables:
 *   - mivora.db.mode     / MIVORA_DB_MODE     ("mysql" or "h2")
 *   - mivora.db.url      / MIVORA_DB_URL
 *   - mivora.db.user     / MIVORA_DB_USER
 *   - mivora.db.password / MIVORA_DB_PASSWORD
 *   - mivora.show.sql    / MIVORA_SHOW_SQL    ("true" or "false")
 *   - mivora.hbm2ddl     / MIVORA_HBM2DDL     ("update", "create-drop", "validate", etc.)
 */
public final class HibernateConfig {

    private HibernateConfig() {
    }

    public static Configuration buildConfiguration() {
        String mode = resolve("mivora.db.mode", "MIVORA_DB_MODE", "mysql").toLowerCase();
        Configuration cfg = new Configuration();

        if ("h2".equals(mode)) {
            cfg.setProperty("hibernate.connection.driver_class", "org.h2.Driver");
            cfg.setProperty("hibernate.connection.url", resolve(
                    "mivora.db.url",
                    "MIVORA_DB_URL",
                    "jdbc:h2:mem:mivorashop_db;DB_CLOSE_DELAY=-1;MODE=MySQL"
            ));
            cfg.setProperty("hibernate.connection.username", resolve("mivora.db.user", "MIVORA_DB_USER", "sa"));
            cfg.setProperty("hibernate.connection.password", resolve("mivora.db.password", "MIVORA_DB_PASSWORD", ""));
            cfg.setProperty("hibernate.hbm2ddl.auto", resolve("mivora.hbm2ddl", "MIVORA_HBM2DDL", "create-drop"));
            cfg.setProperty("hibernate.show_sql", resolve("mivora.show.sql", "MIVORA_SHOW_SQL", "false"));
            cfg.setProperty("hibernate.format_sql", "true");
            cfg.setProperty("hibernate.cache.use_second_level_cache", "false");
            registerEntities(cfg);
        } else {
            cfg.configure("hibernate.cfg.xml");
            overrideIfPresent(cfg, "hibernate.connection.url", "mivora.db.url", "MIVORA_DB_URL");
            overrideIfPresent(cfg, "hibernate.connection.username", "mivora.db.user", "MIVORA_DB_USER");
            overrideIfPresent(cfg, "hibernate.connection.password", "mivora.db.password", "MIVORA_DB_PASSWORD");
            overrideIfPresent(cfg, "hibernate.show_sql", "mivora.show.sql", "MIVORA_SHOW_SQL");
            overrideIfPresent(cfg, "hibernate.hbm2ddl.auto", "mivora.hbm2ddl", "MIVORA_HBM2DDL");
        }
        return cfg;
    }

    public static String getActiveMode() {
        return resolve("mivora.db.mode", "MIVORA_DB_MODE", "mysql").toLowerCase();
    }

    private static void registerEntities(Configuration cfg) {
        cfg.addAnnotatedClass(User.class);
        cfg.addAnnotatedClass(UserProfile.class);
        cfg.addAnnotatedClass(Category.class);
        cfg.addAnnotatedClass(Tag.class);
        cfg.addAnnotatedClass(Product.class);
        cfg.addAnnotatedClass(Order.class);
        cfg.addAnnotatedClass(OrderItem.class);
    }

    private static void overrideIfPresent(Configuration cfg, String key, String sysProp, String envVar) {
        String value = resolve(sysProp, envVar, null);
        if (value != null && !value.isBlank()) {
            cfg.setProperty(key, value);
        }
    }

    private static String resolve(String sysProp, String envVar, String defaultValue) {
        String sys = System.getProperty(sysProp);
        if (sys != null && !sys.isBlank()) {
            return sys.trim();
        }
        String env = System.getenv(envVar);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return defaultValue;
    }
}
