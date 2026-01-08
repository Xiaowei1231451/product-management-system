-- Insert initial roles
INSERT INTO roles (name, description) VALUES 
('USER', '普通用户'),
('EDITOR', '编辑者'),
('PRODUCT_ADMIN', '产品管理员')
ON DUPLICATE KEY UPDATE description=VALUES(description);

-- Insert admin user (password: admin123, encoded with BCrypt)
INSERT INTO users (username, password, email, provider) VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'admin@example.com', 'local')
ON DUPLICATE KEY UPDATE password=VALUES(password);

-- Assign PRODUCT_ADMIN role to admin user
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id 
FROM users u, roles r 
WHERE u.username = 'admin' AND r.name = 'PRODUCT_ADMIN'
ON DUPLICATE KEY UPDATE user_id=VALUES(user_id);
