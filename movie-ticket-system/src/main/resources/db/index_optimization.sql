-- 用户表索引优化
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_phone ON users(phone);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_status ON users(status);
CREATE INDEX idx_users_created_time ON users(created_time);

-- 影片表索引优化
CREATE INDEX idx_films_title ON films(title);
CREATE INDEX idx_films_type ON films(type);
CREATE INDEX idx_films_status ON films(status);
CREATE INDEX idx_films_created_time ON films(created_time);
CREATE INDEX idx_films_play_count ON films(play_count);

-- 影院表索引优化
CREATE INDEX idx_cinemas_name ON cinemas(name);
CREATE INDEX idx_cinemas_city ON cinemas(city);
CREATE INDEX idx_cinemas_district ON cinemas(district);
CREATE INDEX idx_cinemas_status ON cinemas(status);

-- 影厅表索引优化
CREATE INDEX idx_halls_cinema_id ON halls(cinema_id);
CREATE INDEX idx_halls_name ON halls(name);
CREATE INDEX idx_halls_status ON halls(status);

-- 座位表索引优化
CREATE INDEX idx_seats_hall_id ON seats(hall_id);
CREATE INDEX idx_seats_row ON seats(row);
CREATE INDEX idx_seats_column ON seats(column);
CREATE INDEX idx_seats_status ON seats(status);

-- 排片表索引优化
CREATE INDEX idx_schedules_film_id ON schedules(film_id);
CREATE INDEX idx_schedules_cinema_id ON schedules(cinema_id);
CREATE INDEX idx_schedules_hall_id ON schedules(hall_id);
CREATE INDEX idx_schedules_start_time ON schedules(start_time);
CREATE INDEX idx_schedules_status ON schedules(status);

-- 订单表索引优化
CREATE INDEX idx_orders_user_id ON orders(user_id);
CREATE INDEX idx_orders_order_no ON orders(order_no);
CREATE INDEX idx_orders_schedule_id ON orders(schedule_id);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_created_time ON orders(created_time);

-- 退票申请表索引优化
CREATE INDEX idx_refund_applications_user_id ON refund_applications(user_id);
CREATE INDEX idx_refund_applications_order_id ON refund_applications(order_id);
CREATE INDEX idx_refund_applications_status ON refund_applications(status);
CREATE INDEX idx_refund_applications_created_time ON refund_applications(created_time);

-- 管理员表索引优化
CREATE INDEX idx_administrators_username ON administrators(username);
CREATE INDEX idx_administrators_status ON administrators(status);

-- 系统配置表索引优化
CREATE INDEX idx_system_configs_key ON system_configs(key);
CREATE INDEX idx_system_configs_status ON system_configs(status);
