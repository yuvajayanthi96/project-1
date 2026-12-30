package com.mivorashop.service;

import com.mivorashop.dao.OrderDAO;
import com.mivorashop.entity.Order;
import com.mivorashop.entity.OrderStatus;
import java.util.List;
import java.util.Map;

public class OrderService {

    private final OrderDAO orderDAO = new OrderDAO();

    public Order placeOrder(String orderNumber, Long customerId, Map<Long, Integer> productQuantities) {
        if (orderNumber == null || orderNumber.isBlank()) {
            throw new IllegalArgumentException("Order number is required");
        }
        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException("Valid customer ID is required");
        }
        if (productQuantities == null || productQuantities.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }
        return orderDAO.placeOrder(orderNumber.trim(), customerId, productQuantities);
    }

    public List<Order> getCustomerOrders(String customerEmail) {
        return orderDAO.findOrdersByCustomerEmail(customerEmail);
    }

    public boolean updateOrderStatus(Long orderId, OrderStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Order status is required");
        }
        return orderDAO.updateStatus(orderId, status);
    }

    public boolean deleteOrder(Long orderId) {
        return orderDAO.deleteById(orderId);
    }

    public List<Order> getCustomerOrders(Long customerId) {
        return orderDAO.findOrdersByCustomerId(customerId);
    }

    public Order getOrderDetails(Long orderId) {
        return orderDAO.findById(orderId);
    }
}
