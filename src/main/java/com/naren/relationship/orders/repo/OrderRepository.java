package com.naren.relationship.orders.repo;

import com.naren.relationship.orders.entity.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    // Fetch Order with its items
    @Override
    @EntityGraph(attributePaths = "orderItems")
    Optional<Order> findById(Long id);

    // Fetch all Orders with their items
    @Override
    @EntityGraph(attributePaths = "orderItems")
    List<Order> findAll();
}
