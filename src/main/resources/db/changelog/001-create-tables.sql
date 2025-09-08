-- =======================
-- ORDER TABLE
-- =======================
CREATE TABLE `orders`
(
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(255)
);

-- =======================
-- ORDER ITEM TABLE
-- =======================
CREATE TABLE `order_items`
(
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT,
    quantity INT,
    product  VARCHAR(255),
    FOREIGN KEY (order_id) REFERENCES orders (id)
);
