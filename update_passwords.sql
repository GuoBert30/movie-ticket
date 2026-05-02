-- 更新用户和管理员的密码哈希值
-- 原来的哈希值格式不正确，导致BCrypt验证失败

USE `movie_ticket_system`;

-- 更新用户密码
UPDATE `users` SET `password` = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy' WHERE `username` IN ('zhangsan', 'lisi', 'wangwu', 'zhaoliu', 'qianqi', 'sunba', 'zhoujiu', 'wushi');

-- 更新管理员密码
UPDATE `administrators` SET `password` = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy' WHERE `username` IN ('admin', 'operator1', 'operator2');

SELECT '密码哈希值更新完成！' AS message;
SELECT '所有用户和管理员的密码现在都是: 123456' AS password_info;
