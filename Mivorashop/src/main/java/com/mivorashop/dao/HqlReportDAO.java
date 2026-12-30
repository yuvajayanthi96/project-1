package com.mivorashop.dao;

import com.mivorashop.dto.CategoryStatsDTO;
import com.mivorashop.entity.Product;
import com.mivorashop.util.HibernateUtil;
import java.math.BigDecimal;
import java.util.List;

/**
 * Demonstrates all major Hibernate 6 HQL query features using Entity class names
 * and Java property names (never SQL table/column names), plus a native SQL comparison.
 */
public class HqlReportDAO {

    // 1. SELECT + WHERE + AND / OR + ORDER BY (Named Parameters)
    public List<Product> findByConditionAndOr(BigDecimal minPrice, int maxStock, String keyword) {
        return HibernateUtil.executeReadOnly(session ->
                session.createSelectionQuery(
                                "SELECT p FROM Product p "
                                        + "WHERE (p.price >= :minPrice AND p.active = true) "
                                        + "   OR (p.stock <= :maxStock AND LOWER(p.productName) LIKE LOWER(:keyword)) "
                                        + "ORDER BY p.price DESC, p.productName ASC",
                                Product.class)
                        .setParameter("minPrice", minPrice)
                        .setParameter("maxStock", maxStock)
                        .setParameter("keyword", "%" + keyword + "%")
                        .list()
        );
    }

    // 2. Positional Parameters (?1, ?2)
    public List<Product> findWithPositionalParameters(BigDecimal minPrice, int minStock) {
        return HibernateUtil.executeReadOnly(session ->
                session.createSelectionQuery(
                                "SELECT p FROM Product p WHERE p.price >= ?1 AND p.stock >= ?2 ORDER BY p.stock DESC",
                                Product.class)
                        .setParameter(1, minPrice)
                        .setParameter(2, minStock)
                        .list()
        );
    }

    // 3. Aggregate Functions: COUNT, SUM, AVG, MIN, MAX
    public Object[] getInventorySummary() {
        return HibernateUtil.executeReadOnly(session ->
                session.createSelectionQuery(
                                "SELECT COUNT(p.id), SUM(p.stock), AVG(p.price), MIN(p.price), MAX(p.price) FROM Product p",
                                Object[].class)
                        .uniqueResult()
        );
    }

    // 4. GROUP BY + HAVING + Constructor Projection DTO
    public List<CategoryStatsDTO> getCategoryStatsHavingMinProducts(long minProductCount) {
        return HibernateUtil.executeReadOnly(session ->
                session.createSelectionQuery(
                                "SELECT new com.mivorashop.dto.CategoryStatsDTO("
                                        + "c.name, COUNT(p.id), COALESCE(SUM(p.stock), 0L), "
                                        + "COALESCE(AVG(p.price), 0.0), MIN(p.price), MAX(p.price)) "
                                        + "FROM Category c LEFT JOIN c.products p "
                                        + "GROUP BY c.name "
                                        + "HAVING COUNT(p.id) >= :minCount "
                                        + "ORDER BY COUNT(p.id) DESC, c.name ASC",
                                CategoryStatsDTO.class)
                        .setParameter("minCount", minProductCount)
                        .list()
        );
    }

    // 5. INNER JOIN across @ManyToOne / @ManyToMany
    public List<Object[]> findProductsWithTagsInnerJoin() {
        return HibernateUtil.executeReadOnly(session ->
                session.createSelectionQuery(
                                "SELECT p.productName, c.name, t.name "
                                        + "FROM Product p "
                                        + "INNER JOIN p.category c "
                                        + "INNER JOIN p.tags t "
                                        + "ORDER BY p.productName ASC, t.name ASC",
                                Object[].class)
                        .list()
        );
    }

    // 6. LEFT JOIN showing Categories even if they have 0 products
    public List<Object[]> findAllCategoriesWithProductCountsLeftJoin() {
        return HibernateUtil.executeReadOnly(session ->
                session.createSelectionQuery(
                                "SELECT c.name, COUNT(p.id) "
                                        + "FROM Category c "
                                        + "LEFT JOIN c.products p "
                                        + "GROUP BY c.name "
                                        + "ORDER BY c.name ASC",
                                Object[].class)
                        .list()
        );
    }

    // 7. JOIN between User, Order, and OrderItem
    public List<Object[]> findCustomerSpendingSummary() {
        return HibernateUtil.executeReadOnly(session ->
                session.createSelectionQuery(
                                "SELECT u.name, u.email, COUNT(DISTINCT o.id), SUM(o.totalAmount) "
                                        + "FROM Order o "
                                        + "JOIN o.customer u "
                                        + "GROUP BY u.name, u.email "
                                        + "ORDER BY SUM(o.totalAmount) DESC",
                                Object[].class)
                        .list()
        );
    }

    // 8. Native SQL Query comparison (uses SQL table/column names directly)
    public List<Object[]> findTopProductsNativeSql(int limit) {
        return HibernateUtil.executeReadOnly(session ->
                session.createNativeQuery(
                                "SELECT product_name, price, stock FROM products ORDER BY price DESC",
                                Object[].class)
                        .setMaxResults(limit)
                        .list()
        );
    }
}
