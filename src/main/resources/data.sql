-- Chèn sản phẩm mẫu (Nếu trùng SKU sẽ không chèn đè)
INSERT INTO products (id, sku, name, price, created_at)
VALUES (1, 'PROD001', 'Laptop Dell XPS 15', 1500.00, NOW())
ON DUPLICATE KEY UPDATE name=name;

INSERT INTO products (id, sku, name, price, created_at)
VALUES (2, 'PROD002', 'iPhone 15 Pro', 1200.00, NOW())
ON DUPLICATE KEY UPDATE name=name;

INSERT INTO products (id, sku, name, price, created_at)
VALUES (3, 'PROD003', 'Bàn phím cơ Keychron K2', 80.00, NOW())
ON DUPLICATE KEY UPDATE name=name;

INSERT INTO products (id, sku, name, price, created_at)
VALUES (4, 'PROD004', 'Chuột Logitech MX Master 3S', 100.00, NOW())
ON DUPLICATE KEY UPDATE name=name;

INSERT INTO products (id, sku, name, price, created_at)
VALUES (5, 'PROD005', 'Tai nghe Sony WH-1000XM5', 350.00, NOW())
ON DUPLICATE KEY UPDATE name=name;

-- Chèn tồn kho mẫu tương ứng (Nếu trùng ID sản phẩm sẽ giữ nguyên lượng tồn kho hiện tại)
INSERT INTO inventory (id, product_id, stock_quantity, reserved_quantity, updated_at)
VALUES (1, 1, 10, 0, NOW())
ON DUPLICATE KEY UPDATE product_id=product_id;

INSERT INTO inventory (id, product_id, stock_quantity, reserved_quantity, updated_at)
VALUES (2, 2, 15, 0, NOW())
ON DUPLICATE KEY UPDATE product_id=product_id;

INSERT INTO inventory (id, product_id, stock_quantity, reserved_quantity, updated_at)
VALUES (3, 3, 50, 0, NOW())
ON DUPLICATE KEY UPDATE product_id=product_id;

INSERT INTO inventory (id, product_id, stock_quantity, reserved_quantity, updated_at)
VALUES (4, 4, 5, 0, NOW())
ON DUPLICATE KEY UPDATE product_id=product_id;

INSERT INTO inventory (id, product_id, stock_quantity, reserved_quantity, updated_at)
VALUES (5, 5, 0, 0, NOW())
ON DUPLICATE KEY UPDATE product_id=product_id;

-- Chèn user mặc định (Password BCrypt hash cho: Admin@123 / Staff@123)
-- Các hash dưới đây được tạo bằng BCrypt và có thể dùng để đăng nhập trực tiếp.
INSERT INTO users (id, username, email, password, role, enabled, created_at)
VALUES (1, 'admin', 'admin@ecomlogistics.vn',
    '$2a$10$FqtNmTUIN7KAXq8QZ/xNzeu.m1HT5xrFoc7XSJHQoV2wzW0c8jLz.',
    'ROLE_ADMIN', true, NOW())
ON DUPLICATE KEY UPDATE username=username;

INSERT INTO users (id, username, email, password, role, enabled, created_at)
VALUES (2, 'staff01', 'staff01@ecomlogistics.vn',
    '$2a$10$ysvxEw7xJqD/mjEQXvo0muNozRsW/Cc1lHXYk6oCOCIXsAvROu15m',
    'ROLE_STAFF', true, NOW())
ON DUPLICATE KEY UPDATE username=username;


