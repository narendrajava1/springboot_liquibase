package com.naren.relationship.orders.repo;

import com.naren.relationship.orders.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
