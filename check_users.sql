-- 查询数据库中的用户和管理员数据
USE `movie_ticket_system`;

-- 查询普通用户
SELECT id, username, nickname, phone, email, status FROM users;

-- 查询管理员
SELECT id, username, real_name, role, status FROM administrators;
