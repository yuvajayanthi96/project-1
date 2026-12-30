package com.mivorashop.dao;

import com.mivorashop.entity.Order;
import com.mivorashop.entity.OrderItem;
import com.mivorashop.entity.OrderStatus;
import com.mivorashop.entity.Product;
import com.mivorashop.entity.User;
import com.mivorashop.util.HibernateUtil;
import org.hibernate.Hibernate;
import java.util.List;
import java.util.Map;

public class OrderDAO {

    /**
     * Atomically creates an order, verifies stock for every item, decrements product stock,
     * and rolls back completely if any item has insufficient stock or is missing.
     */
    public Order placeOrder(String orderNumber, Long customerId, Map<Long, Integer> productQuantities) {
        return HibernateUtil.executeInTransaction(session -> {
            User customer = session.get(User.class, customerId);
            if (customer == null) {
                throw new IllegalArgumentException("Customer not found: ID " + customerId);
            }

            Order order = new Order(orderNumber, customer, OrderStatus.CONFIRMED);
            for (Map.Entry<Long, Integer> entry : productQuantities.entrySet()) {
                Long productId = entry.getKey();
                int qty = entry.getValue();
                if (qty <= 0) {
                    throw new IllegalArgumentException("Quantity must be positive for product ID " + productId);
                }

                Product product = session.get(Product.class, productId);
                if (product == null) {
                    throw new IllegalArgumentException("Product not found: ID " + productId);
                }
                if (product.getStock() < qty) {
                    throw new IllegalStateException(
                            "Insufficient stock for " + product.getProductName()
                                    + " (available=" + product.getStock() + ", requested=" + qty + ")");
                }

                product.setStock(product.getStock() - qty);
                order.addItem(new OrderItem(product, qty));
            }

            session.persist(order);
            return order;
        });
    }

    public Order findById(Long id) {
        return HibernateUtil.executeReadOnly(session -> {
            Order order = session.get(Order.class, id);
            if (order != null) {
                Hibernate.initialize(order.getCustomer());
                Hibernate.initialize(order.getItems());
            }
            return order;
        });
    }

    public List<Order> findOrdersByCustomerEmail(String email) {
        String normalized = User.normalizeEmail(email);
        return HibernateUtil.executeReadOnly(session ->
                session.createSelectionQuery(
                                "SELECT DISTINCT o FROM Order o "
                                        + "JOIN FETCH o.customer u "
                                        + "LEFT JOIN FETCH o.items i "
                                        + "WHERE u.email = :email "
                                        + "ORDER BY o.orderedAt DESC",
                                Order.class)
                        .setParameter("email", normalized)
                        .list()
        );
    }

    public List<Order> findOrdersByCustomerId(Long customerId) {
        return HibernateUtil.executeReadOnly(session ->
                session.createSelectionQuery(
                                "SELECT DISTINCT o FROM Order o "
                                        + "JOIN FETCH o.customer u "
                                        + "LEFT JOIN FETCH o.items i "
                                        + "WHERE u.id = :customerId "
                                        + "ORDER BY o.orderedAt DESC",
                                Order.class)
                        .setParameter("customerId", customerId)
                        .list()
        );
    }

    public boolean updateStatus(Long orderId, OrderStatus status) {
        return HibernateUtil.executeInTransaction(session -> {
            Order order = session.get(Order.class, orderId);
            if (order == null) {
                return false;
            }
            order.setStatus(status);
            return true;
        });
    }

    public boolean deleteById(Long id) {
        return HibernateUtil.executeInTransaction(session -> {
            Order order = session.get(Order.class, id);
            if (order == null) {
                return false;
            }
            session.remove(order);
            return true;
        });
    }
}
