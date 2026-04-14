-- 创建测试数据库
CREATE DATABASE IF NOT EXISTS test_db;

USE test_db;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL ,
    email VARCHAR(100) NOT NULL ,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    age INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    ) ;

-- 产品表
CREATE TABLE IF NOT EXISTS products (
                                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                        name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    stock_quantity INT NOT NULL,
    sku VARCHAR(50) NOT NULL ,
    category VARCHAR(50),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
                                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                      user_id BIGINT NOT NULL,
                                      order_number VARCHAR(50) NOT NULL ,
    total_amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    shipping_address VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
    );

-- 订单项表
CREATE TABLE IF NOT EXISTS order_items (
                                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                           order_id BIGINT NOT NULL,
                                           product_id BIGINT NOT NULL,
                                           quantity INT NOT NULL,
                                           unit_price DECIMAL(10,2) NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
    );

-- 插入测试数据

-- 插入测试用户
INSERT INTO users (username, email, password, first_name, last_name, age) VALUES
('admin', 'admin@example.com', 'admin123', '管理员', '系统', 30),
('user1', 'user1@example.com', 'user123', '张', '三', 25),
('user2', 'user2@example.com', 'user123', '李', '四', 28),
('user3', 'user3@example.com', 'user123', '王', '五', 35),
('user4', 'user4@example.com', 'user123', '赵', '六', 22),
('user5', 'user5@example.com', 'user123', '钱', '七', 40),
('testuser', 'test@example.com', 'test123', '测试', '用户', 26);

-- 插入测试产品
INSERT INTO products (name, description, price, stock_quantity, sku, category, is_active) VALUES
('笔记本电脑', '高性能笔记本电脑，适合办公和游戏', 5999.99, 50, 'LAP-001', '电子产品', TRUE),
('无线鼠标', '人体工学设计无线鼠标', 89.99, 200, 'MOU-001', '电子产品', TRUE),
('机械键盘', '青轴机械键盘，手感优秀', 299.99, 100, 'KEY-001', '电子产品', TRUE),
('显示器', '27寸4K显示器', 1299.99, 30, 'MON-001', '电子产品', TRUE),
('USB集线器', '7口USB 3.0集线器', 49.99, 150, 'HUB-001', '配件', TRUE),
('手机支架', '可调节角度手机支架', 19.99, 300, 'STN-001', '配件', TRUE),
('耳机', '降噪蓝牙耳机', 399.99, 80, 'EAR-001', '电子产品', TRUE),
('移动电源', '10000mAh移动电源', 79.99, 120, 'PWR-001', '配件', TRUE),
('数据线', 'Type-C数据线1.5米', 15.99, 500, 'CBL-001', '配件', TRUE),
('平板电脑', '10寸平板电脑', 1999.99, 40, 'TAB-001', '电子产品', TRUE);

-- 插入测试订单
INSERT INTO orders (user_id, order_number, total_amount, status, shipping_address) VALUES
(2, 'ORD-2023-001', 6089.98, 'COMPLETED', '北京市朝阳区xxx街道xxx号'),
(3, 'ORD-2023-002', 389.98, 'PROCESSING', '上海市浦东新区xxx路xxx号'),
(4, 'ORD-2023-003', 1299.99, 'SHIPPED', '广州市天河区xxx大道xxx号'),
(5, 'ORD-2023-004', 1699.98, 'PENDING', '深圳市南山区xxx路xxx号'),
(6, 'ORD-2023-005', 95.98, 'COMPLETED', '成都市高新区xxx街xxx号');

-- 插入测试订单项
INSERT INTO order_items (order_id, product_id, quantity, unit_price, total_price) VALUES
(1, 1, 1, 5999.99, 5999.99),
(1, 2, 1, 89.99, 89.99),
(2, 3, 1, 299.99, 299.99),
(2, 5, 1, 49.99, 49.99),
(2, 6, 1, 19.99, 19.99),
(3, 4, 1, 1299.99, 1299.99),
(4, 1, 1, 5999.99, 5999.99),
(4, 7, 1, 399.99, 399.99),
(5, 2, 1, 89.99, 89.99),
(5, 6, 1, 19.99, 19.99);

-- 创建一些自定义函数的测试数据
INSERT INTO users (username, email, password, first_name, last_name, age) VALUES
('batchuser1', 'batchuser1@example.com', 'password123', '批量', '用户1', 20),
('batchuser2', 'batchuser2@example.com', 'password123', '批量', '用户2', 21),
('batchuser3', 'batchuser3@example.com', 'password123', '批量', '用户3', 22),
('batchuser4', 'batchuser4@example.com', 'password123', '批量', '用户4', 23),
('batchuser5', 'batchuser5@example.com', 'password123', '批量', '用户5', 24);

INSERT INTO products (name, description, price, stock_quantity, sku, category, is_active) VALUES
('批量产品1', '批量测试产品1', 100.00, 100, 'BATCH-001', '测试分类', TRUE),
('批量产品2', '批量测试产品2', 110.00, 110, 'BATCH-002', '测试分类', TRUE),
('批量产品3', '批量测试产品3', 120.00, 120, 'BATCH-003', '测试分类', TRUE),
('批量产品4', '批量测试产品4', 130.00, 130, 'BATCH-004', '测试分类', TRUE),
('批量产品5', '批量测试产品5', 140.00, 140, 'BATCH-005', '测试分类', TRUE);


