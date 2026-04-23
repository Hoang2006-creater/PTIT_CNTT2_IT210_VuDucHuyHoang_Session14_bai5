INSERT INTO vendor (id, name) VALUES
(1, 'Vendor A'),
(2, 'Vendor B'),
(3, 'Vendor C');

INSERT INTO wallet (id, owner_type, owner_id, owner_name, balance) VALUES
(1, 'CUSTOMER', 1001, 'Customer Main Wallet', 500000.00),
(101, 'VENDOR', 1, 'Vendor A Wallet', 0.00),
(102, 'VENDOR', 2, 'Vendor B Wallet', 0.00),
(103, 'VENDOR', 3, 'Vendor C Wallet', 0.00);

INSERT INTO product (id, name, vendor_id, price, stock) VALUES
(1, 'Java Core Course', 1, 120000.00, 10),
(2, 'Spring Boot Course', 2, 180000.00, 8),
(3, 'SQL Masterclass', 1, 95000.00, 7),
(4, 'Docker Basic', 3, 110000.00, 4),
(5, 'Frontend Bundle', 2, 130000.00, 5);

