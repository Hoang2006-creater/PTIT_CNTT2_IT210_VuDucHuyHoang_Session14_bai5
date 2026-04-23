DROP TABLE IF EXISTS payment_audit;
DROP TABLE IF EXISTS order_item;
DROP TABLE IF EXISTS payment_order;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS wallet;
DROP TABLE IF EXISTS vendor;

CREATE TABLE vendor (
    id BIGINT PRIMARY KEY,
    name VARCHAR(120) NOT NULL
);

CREATE TABLE wallet (
    id BIGINT PRIMARY KEY,
    owner_type VARCHAR(20) NOT NULL,
    owner_id BIGINT,
    owner_name VARCHAR(120) NOT NULL,
    balance DECIMAL(19, 2) NOT NULL DEFAULT 0
);

CREATE TABLE product (
    id BIGINT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    vendor_id BIGINT NOT NULL,
    price DECIMAL(19, 2) NOT NULL,
    stock INT NOT NULL,
    CONSTRAINT fk_product_vendor FOREIGN KEY (vendor_id) REFERENCES vendor (id)
);

CREATE TABLE payment_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_wallet_id BIGINT NOT NULL,
    total_amount DECIMAL(19, 2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_order_wallet FOREIGN KEY (customer_wallet_id) REFERENCES wallet (id)
);

CREATE TABLE order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    vendor_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(19, 2) NOT NULL,
    line_total DECIMAL(19, 2) NOT NULL,
    CONSTRAINT fk_item_order FOREIGN KEY (order_id) REFERENCES payment_order (id),
    CONSTRAINT fk_item_product FOREIGN KEY (product_id) REFERENCES product (id),
    CONSTRAINT fk_item_vendor FOREIGN KEY (vendor_id) REFERENCES vendor (id)
);

CREATE TABLE payment_audit (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT,
    vendor_id BIGINT,
    stage VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL,
    message VARCHAR(255),
    created_at TIMESTAMP NOT NULL
);

