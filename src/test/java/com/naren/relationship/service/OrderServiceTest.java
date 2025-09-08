package com.naren.relationship.service;

import com.naren.relationship.orders.entity.Order;
import com.naren.relationship.orders.entity.OrderItem;
import com.naren.relationship.orders.repo.OrderRepository;
import com.naren.relationship.orders.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    public void testSaveOrder_ShouldSaveOrderWithOrderItems() {
        // Prepare order with order items
        Order order = new Order();
        order.setCustomerName("Test Customer");

        OrderItem item1 = new OrderItem();
        item1.setProduct("Product A");
        item1.setQuantity(2);

        OrderItem item2 = new OrderItem();
        item2.setProduct("Product B");
        item2.setQuantity(3);

        List<OrderItem> items = List.of(item1, item2);
        order.setOrderItems(items);

        // Mock orderRepository.save to return the passed order
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Call service method
        Order savedOrder = orderService.saveOrder(order);

        // Verify each order item has its order set
        for (OrderItem item : savedOrder.getOrderItems()) {
            assertEquals(savedOrder, item.getOrder());
        }

        // Verify that save was called once
        verify(orderRepository, times(1)).save(order);
    }

    @Test
    public void testGetAllOrders() {
        List<Order> mockOrders = List.of(new Order(), new Order());
        when(orderRepository.findAll()).thenReturn(mockOrders);

        List<Order> orders = orderService.getAllOrders();

        assertEquals(2, orders.size());
        verify(orderRepository).findAll();
    }

    @Test
    public void testGetOrderById_Found() {
        Order order = new Order();
        order.setId(1L);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        Optional<Order> result = orderService.getOrderById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
    }

    @Test
    public void testGetOrderById_NotFound() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        Optional<Order> result = orderService.getOrderById(1L);

        assertFalse(result.isPresent());
    }

    @Test
    void deleteOrderById_found_deletes() {
        when(orderRepository.existsById(1L)).thenReturn(true);

        boolean result = orderService.deleteOrderById(1L);

        assertTrue(result);
        verify(orderRepository).deleteById(1L);
    }

    @Test
    void deleteOrderById_notFound_returnsFalse() {
        when(orderRepository.existsById(1L)).thenReturn(false);

        boolean result = orderService.deleteOrderById(1L);

        assertFalse(result);
        verify(orderRepository, never()).deleteById(any(Long.class));
    }
}
