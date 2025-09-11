package com.naren.relationship.orders.service;

import com.naren.relationship.orders.entity.Order;
import com.naren.relationship.orders.entity.OrderItem;
import com.naren.relationship.orders.repo.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;

    public Order saveOrder(Order order) {
        for (OrderItem item : order.getOrderItems()) {
            item.setOrder(order); // Establish bi-directional relationship
        }
        return orderRepository.save(order); // CascadeType.ALL will persist the orderItems as well
    }

    public Order updateOrder(Order order) {
        if (order.getId() == null || !orderRepository.existsById(order.getId())) {
            throw new RuntimeException("Order not found or id missing for update");
        }
        return orderRepository.save(order);
    }

    // Get all orders
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Get order by ID
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    // Delete order by ID
    public boolean deleteOrderById(Long id) {
        if (orderRepository.existsById(id)) {
            orderRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
