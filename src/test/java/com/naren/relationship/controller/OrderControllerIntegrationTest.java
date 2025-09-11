package com.naren.relationship.controller;

import com.naren.relationship.SpringbootDataJpaRelationshipApplication;
import com.naren.relationship.orders.entity.Order;
import com.naren.relationship.orders.entity.OrderItem;
import com.naren.relationship.orders.repo.OrderItemRepository;
import com.naren.relationship.orders.repo.OrderRepository;
import org.junit.ClassRule;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = SpringbootDataJpaRelationshipApplication.class, properties = "grpc.server.port=-1")
@AutoConfigureMockMvc
@ActiveProfiles("tc")
public class OrderControllerIntegrationTest {
    @ClassRule
    @ServiceConnection
    public static MySQLContainer<?> mysqlContainer = new MySQLContainer<>("mysql:8.0.33")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @BeforeEach
    public void setup() {
        orderRepository.deleteAll();
        Order order = new Order();
        order.setCustomerName("Test Customer");
        orderRepository.save(order);
    }

    @Test
    public void createOrder_ShouldReturnCreatedOrder() throws Exception {
        String newOrderJson = """
                  {
                    "customerName": "Jane Doe",
                    "orderItems": [
                      { "product": "Apple", "quantity": 3 },
                      { "product": "Orange", "quantity": 5 }
                    ]
                  }
                """;

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(newOrderJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.customerName").value("Jane Doe"))
                .andExpect(jsonPath("$.orderItems.length()").value(2));
    }

    @Test
    public void testGetAllOrders() throws Exception {
        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].customerName").value("Test Customer"));
    }

    @Test
    public void testGetOrderById() throws Exception {
        Order order = orderRepository.findAll().get(0);
        mockMvc.perform(get("/orders/" + order.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Test Customer"));
    }

    @Test
    public void testGetOrderById_NotFound() throws Exception {
        mockMvc.perform(get("/orders/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteOrder_removesOrderAndItems() throws Exception {
        Order order = new Order();
        order.setCustomerName("CascadeDel");

        OrderItem item1 = new OrderItem();
        item1.setProduct("A");
        item1.setQuantity(1);
        OrderItem item2 = new OrderItem();
        item2.setProduct("B");
        item2.setQuantity(2);

        order.setOrderItems(List.of(item1, item2));
        item1.setOrder(order);
        item2.setOrder(order);

        orderRepository.save(order);

        mockMvc.perform(delete("/orders/" + order.getId()))
                .andExpect(status().isNoContent());

        Assertions.assertFalse(orderRepository.findById(order.getId()).isPresent());
        Assertions.assertTrue(orderItemRepository.findAll().isEmpty());
    }

}
