# 电影票务系统MySQL数据库设计文档

## 1. 设计概述

### 1.1 设计目标
本数据库设计基于电影票务系统的功能需求，旨在构建一个高效、可靠、安全的数据库系统，支持用户管理、影片管理、影院管理、排片管理、订单管理等核心功能，并为系统提供良好的性能和可扩展性。

### 1.2 设计原则
- **完整性**: 确保数据的完整性和一致性
- **性能优化**: 优化查询性能，减少响应时间
- **安全性**: 保护敏感数据，防止未授权访问

### 1.3 技术选型
- **数据库系统**: MySQL 5.7
- **存储引擎**: InnoDB
- **字符集**: utf8mb4
- **校对规则**: utf8mb4_unicode_ci

## 2. 数据库整体架构

### 2.1 数据库结构
- **主数据库**: `movie_ticket_system`
- **核心数据表**: 12张
- **辅助数据表**: 4张
- **存储过程**: 8个
- **触发器**: 6个
- **视图**: 4个

### 2.2 表关系图

```mermaid
erDiagram
    USERS ||--o{ ORDERS : "has"
    ORDERS ||--o{ ORDER_ITEMS : "contains"
    CINEMAS ||--o{ HALLS : "has"
    HALLS ||--o{ SEATS : "contains"
    HALLS ||--o{ SCHEDULES : "screens"
    FILMS ||--o{ SCHEDULES : "is_shown_in"
    SCHEDULES ||--o{ ORDERS : "generates"
    SEATS ||--o{ ORDER_ITEMS : "is_booked_in"
    SCHEDULES ||--o{ ORDER_ITEMS : "includes"
    REFUND_APPLICATIONS }o--|| ORDERS : "applies_to"
    FILM_CATEGORIES ||--o{ FILM_CATEGORY_RELATIONS : "relates_to"
    FILMS ||--o{ FILM_CATEGORY_RELATIONS : "belongs_to"
```

## 3. 详细表结构设计

### 3.1 用户表 (users)

| 字段名 | 数据类型 | 约束 | 描述 |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY AUTO_INCREMENT` | 用户ID |
| `username` | `VARCHAR(50)` | `UNIQUE NOT NULL` | 用户名 |
| `phone` | `VARCHAR(20)` | `UNIQUE` | 手机号 |
| `email` | `VARCHAR(100)` | `UNIQUE` | 邮箱 |
| `password` | `VARCHAR(255)` | `NOT NULL` | 密码(BCrypt加密) |
| `nickname` | `VARCHAR(50)` | | 昵称 |
| `avatar` | `VARCHAR(255)` | | 头像URL |
| `gender` | `TINYINT` | `DEFAULT 0` | 性别(0:未知,1:男,2:女) |
| `birth_date` | `DATE` | | 生日 |
| `last_login_time` | `TIMESTAMP` | | 最后登录时间 |
| `created_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |
| `status` | `TINYINT` | `DEFAULT 1` | 状态(0:禁用,1:正常) |

**建表语句**:
```sql
CREATE TABLE `users` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `username` VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
  `phone` VARCHAR(20) UNIQUE COMMENT '手机号',
  `email` VARCHAR(100) UNIQUE COMMENT '邮箱',
  `password` VARCHAR(255) NOT NULL COMMENT '密码',
  `nickname` VARCHAR(50) COMMENT '昵称',
  `avatar` VARCHAR(255) COMMENT '头像URL',
  `gender` TINYINT DEFAULT 0 COMMENT '性别(0:未知,1:男,2:女)',
  `birth_date` DATE COMMENT '生日',
  `last_login_time` TIMESTAMP COMMENT '最后登录时间',
  `created_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `status` TINYINT DEFAULT 1 COMMENT '状态(0:禁用,1:正常)'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 3.2 影片表 (films)

| 字段名 | 数据类型 | 约束 | 描述 |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY AUTO_INCREMENT` | 影片ID |
| `title` | `VARCHAR(100)` | `NOT NULL` | 影片标题 |
| `original_title` | `VARCHAR(100)` | | 原版标题 |
| `director` | `VARCHAR(50)` | | 导演 |
| `actors` | `TEXT` | | 主演 |
| `type` | `VARCHAR(50)` | | 类型 |
| `duration` | `INT` | | 时长(分钟) |
| `release_date` | `DATE` | | 上映日期 |
| `country` | `VARCHAR(50)` | | 国家/地区 |
| `language` | `VARCHAR(50)` | | 语言 |
| `poster_url` | `VARCHAR(255)` | | 海报URL |
| `cover_url` | `VARCHAR(255)` | | 封面URL |
| `trailer_url` | `VARCHAR(255)` | | 预告片URL |
| `description` | `TEXT` | | 描述 |
| `rating` | `DECIMAL(3,1)` | | 评分 |
| `play_count` | `INT` | `DEFAULT 0` | 播放次数 |
| `status` | `TINYINT` | `DEFAULT 1` | 状态(0:下架,1:上映中,2:即将上映) |
| `created_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

**建表语句**:
```sql
CREATE TABLE `films` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `title` VARCHAR(100) NOT NULL COMMENT '影片标题',
  `original_title` VARCHAR(100) COMMENT '原版标题',
  `director` VARCHAR(50) COMMENT '导演',
  `actors` TEXT COMMENT '主演',
  `type` VARCHAR(50) COMMENT '类型',
  `duration` INT COMMENT '时长(分钟)',
  `release_date` DATE COMMENT '上映日期',
  `country` VARCHAR(50) COMMENT '国家/地区',
  `language` VARCHAR(50) COMMENT '语言',
  `poster_url` VARCHAR(255) COMMENT '海报URL',
  `cover_url` VARCHAR(255) COMMENT '封面URL',
  `trailer_url` VARCHAR(255) COMMENT '预告片URL',
  `description` TEXT COMMENT '描述',
  `rating` DECIMAL(3,1) COMMENT '评分',
  `play_count` INT DEFAULT 0 COMMENT '播放次数',
  `status` TINYINT DEFAULT 1 COMMENT '状态(0:下架,1:上映中,2:即将上映)',
  `created_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 3.3 影片分类表 (film_categories)

| 字段名 | 数据类型 | 约束 | 描述 |
| :--- | :--- | :--- | :--- |
| `id` | `INT` | `PRIMARY KEY AUTO_INCREMENT` | 分类ID |
| `name` | `VARCHAR(30)` | `NOT NULL UNIQUE` | 分类名称 |
| `sort` | `INT` | `DEFAULT 0` | 排序权重 |
| `status` | `TINYINT` | `DEFAULT 1` | 状态(0:禁用,1:启用) |
| `created_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

**建表语句**:
```sql
CREATE TABLE `film_categories` (
  `id` INT PRIMARY KEY AUTO_INCREMENT,
  `name` VARCHAR(30) NOT NULL UNIQUE COMMENT '分类名称',
  `sort` INT DEFAULT 0 COMMENT '排序权重',
  `status` TINYINT DEFAULT 1 COMMENT '状态(0:禁用,1:启用)',
  `created_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 3.4 影片分类关系表 (film_category_relations)

| 字段名 | 数据类型 | 约束 | 描述 |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY AUTO_INCREMENT` | 关系ID |
| `film_id` | `BIGINT` | `NOT NULL` | 影片ID |
| `category_id` | `INT` | `NOT NULL` | 分类ID |
| `created_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 创建时间 |

**建表语句**:
```sql
CREATE TABLE `film_category_relations` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `film_id` BIGINT NOT NULL COMMENT '影片ID',
  `category_id` INT NOT NULL COMMENT '分类ID',
  `created_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`film_id`) REFERENCES `films`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`category_id`) REFERENCES `film_categories`(`id`) ON DELETE CASCADE,
  UNIQUE KEY `uk_film_category` (`film_id`, `category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 3.5 影院表 (cinemas)

| 字段名 | 数据类型 | 约束 | 描述 |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY AUTO_INCREMENT` | 影院ID |
| `name` | `VARCHAR(100)` | `NOT NULL` | 影院名称 |
| `address` | `VARCHAR(255)` | `NOT NULL` | 地址 |
| `phone` | `VARCHAR(20)` | | 联系电话 |
| `city` | `VARCHAR(50)` | `NOT NULL` | 城市 |
| `district` | `VARCHAR(50)` | | 区域 |
| `longitude` | `DECIMAL(10,7)` | | 经度 |
| `latitude` | `DECIMAL(10,7)` | | 纬度 |
| `facilities` | `TEXT` | | 设施信息 |
| `description` | `TEXT` | | 描述 |
| `hall_count` | `INT` | `DEFAULT 0` | 影厅数量 |
| `status` | `TINYINT` | `DEFAULT 1` | 状态(0:关闭,1:营业) |
| `created_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

**建表语句**:
```sql
CREATE TABLE `cinemas` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL COMMENT '影院名称',
  `address` VARCHAR(255) NOT NULL COMMENT '地址',
  `phone` VARCHAR(20) COMMENT '联系电话',
  `city` VARCHAR(50) NOT NULL COMMENT '城市',
  `district` VARCHAR(50) COMMENT '区域',
  `longitude` DECIMAL(10,7) COMMENT '经度',
  `latitude` DECIMAL(10,7) COMMENT '纬度',
  `facilities` TEXT COMMENT '设施信息',
  `description` TEXT COMMENT '描述',
  `hall_count` INT DEFAULT 0 COMMENT '影厅数量',
  `status` TINYINT DEFAULT 1 COMMENT '状态(0:关闭,1:营业)',
  `created_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 3.6 影厅表 (halls)

| 字段名 | 数据类型 | 约束 | 描述 |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY AUTO_INCREMENT` | 影厅ID |
| `cinema_id` | `BIGINT` | `NOT NULL` | 影院ID |
| `name` | `VARCHAR(50)` | `NOT NULL` | 影厅名称 |
| `total_seats` | `INT` | `NOT NULL` | 总座位数 |
| `row_count` | `INT` | `NOT NULL` | 行数 |
| `col_count` | `INT` | `NOT NULL` | 列数 |
| `layout_config` | `JSON` | | 座位布局配置 |
| `facilities` | `TEXT` | | 影厅设施 |
| `type` | `VARCHAR(30)` | | 影厅类型(普通厅/IMAX厅等) |
| `status` | `TINYINT` | `DEFAULT 1` | 状态(0:停用,1:启用) |
| `created_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

**建表语句**:
```sql
CREATE TABLE `halls` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `cinema_id` BIGINT NOT NULL COMMENT '影院ID',
  `name` VARCHAR(50) NOT NULL COMMENT '影厅名称',
  `total_seats` INT NOT NULL COMMENT '总座位数',
  `row_count` INT NOT NULL COMMENT '行数',
  `col_count` INT NOT NULL COMMENT '列数',
  `layout_config` JSON COMMENT '座位布局配置',
  `facilities` TEXT COMMENT '影厅设施',
  `type` VARCHAR(30) COMMENT '影厅类型(普通厅/IMAX厅等)',
  `status` TINYINT DEFAULT 1 COMMENT '状态(0:停用,1:启用)',
  `created_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`cinema_id`) REFERENCES `cinemas`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 3.7 座位表 (seats)

| 字段名 | 数据类型 | 约束 | 描述 |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY AUTO_INCREMENT` | 座位ID |
| `hall_id` | `BIGINT` | `NOT NULL` | 影厅ID |
| `row_num` | `INT` | `NOT NULL` | 行号 |
| `col_num` | `INT` | `NOT NULL` | 列号 |
| `seat_code` | `VARCHAR(10)` | `NOT NULL` | 座位编号 |
| `type` | `TINYINT` | `DEFAULT 1` | 座位类型(1:普通,2:情侣座,3:VIP) |
| `status` | `TINYINT` | `DEFAULT 1` | 状态(0:损坏,1:正常) |
| `created_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

**建表语句**:
```sql
CREATE TABLE `seats` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `hall_id` BIGINT NOT NULL COMMENT '影厅ID',
  `row_num` INT NOT NULL COMMENT '行号',
  `col_num` INT NOT NULL COMMENT '列数',
  `seat_code` VARCHAR(10) NOT NULL COMMENT '座位编号',
  `type` TINYINT DEFAULT 1 COMMENT '座位类型(1:普通,2:情侣座,3:VIP)',
  `status` TINYINT DEFAULT 1 COMMENT '状态(0:损坏,1:正常)',
  `created_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`hall_id`) REFERENCES `halls`(`id`) ON DELETE CASCADE,
  UNIQUE KEY `uk_hall_seat` (`hall_id`, `row_num`, `col_num`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 3.8 排片表 (schedules)

| 字段名 | 数据类型 | 约束 | 描述 |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY AUTO_INCREMENT` | 排片ID |
| `cinema_id` | `BIGINT` | `NOT NULL` | 影院ID |
| `hall_id` | `BIGINT` | `NOT NULL` | 影厅ID |
| `film_id` | `BIGINT` | `NOT NULL` | 影片ID |
| `start_time` | `DATETIME` | `NOT NULL` | 开始时间 |
| `end_time` | `DATETIME` | `NOT NULL` | 结束时间 |
| `price` | `DECIMAL(10,2)` | `NOT NULL` | 票价 |
| `booked_seats` | `INT` | `DEFAULT 0` | 已售座位数 |
| `remaining_seats` | `INT` | `NOT NULL` | 剩余座位数 |
| `status` | `TINYINT` | `DEFAULT 1` | 状态(0:取消,1:正常) |
| `created_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

**建表语句**:
```sql
CREATE TABLE `schedules` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `cinema_id` BIGINT NOT NULL COMMENT '影院ID',
  `hall_id` BIGINT NOT NULL COMMENT '影厅ID',
  `film_id` BIGINT NOT NULL COMMENT '影片ID',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME NOT NULL COMMENT '结束时间',
  `price` DECIMAL(10,2) NOT NULL COMMENT '票价',
  `booked_seats` INT DEFAULT 0 COMMENT '已售座位数',
  `remaining_seats` INT NOT NULL COMMENT '剩余座位数',
  `status` TINYINT DEFAULT 1 COMMENT '状态(0:取消,1:正常)',
  `created_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`cinema_id`) REFERENCES `cinemas`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`hall_id`) REFERENCES `halls`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`film_id`) REFERENCES `films`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 3.9 订单表 (orders)

| 字段名 | 数据类型 | 约束 | 描述 |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY AUTO_INCREMENT` | 订单ID |
| `order_no` | `VARCHAR(32)` | `UNIQUE NOT NULL` | 订单号 |
| `user_id` | `BIGINT` | `NOT NULL` | 用户ID |
| `schedule_id` | `BIGINT` | `NOT NULL` | 场次ID |
| `total_amount` | `DECIMAL(10,2)` | `NOT NULL` | 总金额 |
| `payment_amount` | `DECIMAL(10,2)` | `NOT NULL` | 实付金额 |
| `discount_amount` | `DECIMAL(10,2)` | `DEFAULT 0` | 优惠金额 |
| `status` | `TINYINT` | `DEFAULT 0` | 订单状态(0:待支付,1:已支付,2:已取消,3:已退款,4:已完成) |
| `payment_method` | `VARCHAR(20)` | | 支付方式 |
| `payment_time` | `TIMESTAMP` | `NULL` | 支付时间 |
| `expire_time` | `TIMESTAMP` | | 过期时间 |
| `ticket_qr_code` | `VARCHAR(255)` | | 电子票二维码 |
| `refundable` | `TINYINT` | `DEFAULT 1` | 是否可退票(0:不可退,1:可退) |
| `created_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

**建表语句**:
```sql
CREATE TABLE `orders` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `order_no` VARCHAR(32) UNIQUE NOT NULL COMMENT '订单号',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `schedule_id` BIGINT NOT NULL COMMENT '场次ID',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '总金额',
  `payment_amount` DECIMAL(10,2) NOT NULL COMMENT '实付金额',
  `discount_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '优惠金额',
  `status` TINYINT DEFAULT 0 COMMENT '订单状态(0:待支付,1:已支付,2:已取消,3:已退款,4:已完成)',
  `payment_method` VARCHAR(20) COMMENT '支付方式',
  `payment_time` TIMESTAMP NULL COMMENT '支付时间',
  `expire_time` TIMESTAMP COMMENT '过期时间',
  `ticket_qr_code` VARCHAR(255) COMMENT '电子票二维码',
  `refundable` TINYINT DEFAULT 1 COMMENT '是否可退票(0:不可退,1:可退)',
  `created_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`schedule_id`) REFERENCES `schedules`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 3.10 订单详情表 (order_items)

| 字段名 | 数据类型 | 约束 | 描述 |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY AUTO_INCREMENT` | 订单详情ID |
| `order_id` | `BIGINT` | `NOT NULL` | 订单ID |
| `schedule_id` | `BIGINT` | `NOT NULL` | 场次ID |
| `seat_id` | `BIGINT` | `NOT NULL` | 座位ID |
| `seat_code` | `VARCHAR(10)` | `NOT NULL` | 座位号 |
| `price` | `DECIMAL(10,2)` | `NOT NULL` | 单价 |
| `created_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 创建时间 |

**建表语句**:
```sql
CREATE TABLE `order_items` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `schedule_id` BIGINT NOT NULL COMMENT '场次ID',
  `seat_id` BIGINT NOT NULL COMMENT '座位ID',
  `seat_code` VARCHAR(10) NOT NULL COMMENT '座位号',
  `price` DECIMAL(10,2) NOT NULL COMMENT '单价',
  `created_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`order_id`) REFERENCES `orders`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`schedule_id`) REFERENCES `schedules`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`seat_id`) REFERENCES `seats`(`id`) ON DELETE CASCADE,
  UNIQUE KEY `uk_schedule_seat` (`schedule_id`, `seat_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 3.11 退票申请表 (refund_applications)

| 字段名 | 数据类型 | 约束 | 描述 |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY AUTO_INCREMENT` | 申请ID |
| `order_id` | `BIGINT` | `NOT NULL UNIQUE` | 订单ID |
| `user_id` | `BIGINT` | `NOT NULL` | 用户ID |
| `reason` | `TEXT` | `NOT NULL` | 退票原因 |
| `status` | `TINYINT` | `DEFAULT 0` | 状态(0:待处理,1:已批准,2:已拒绝) |
| `refund_amount` | `DECIMAL(10,2)` | | 退款金额 |
| `processed_time` | `TIMESTAMP` | `NULL` | 处理时间 |
| `processor_id` | `BIGINT` | | 处理人ID |
| `created_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

**建表语句**:
```sql
CREATE TABLE `refund_applications` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `order_id` BIGINT NOT NULL UNIQUE COMMENT '订单ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `reason` TEXT NOT NULL COMMENT '退票原因',
  `status` TINYINT DEFAULT 0 COMMENT '状态(0:待处理,1:已批准,2:已拒绝)',
  `refund_amount` DECIMAL(10,2) COMMENT '退款金额',
  `processed_time` TIMESTAMP NULL COMMENT '处理时间',
  `processor_id` BIGINT COMMENT '处理人ID',
  `created_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`order_id`) REFERENCES `orders`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 3.12 管理员表 (administrators)

| 字段名 | 数据类型 | 约束 | 描述 |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY AUTO_INCREMENT` | 管理员ID |
| `username` | `VARCHAR(50)` | `NOT NULL UNIQUE` | 用户名 |
| `password` | `VARCHAR(255)` | `NOT NULL` | 密码 |
| `real_name` | `VARCHAR(50)` | | 真实姓名 |
| `phone` | `VARCHAR(20)` | | 联系电话 |
| `email` | `VARCHAR(100)` | | 邮箱 |
| `role` | `VARCHAR(30)` | `DEFAULT 'operator'` | 角色(super_admin/operator) |
| `status` | `TINYINT` | `DEFAULT 1` | 状态(0:禁用,1:启用) |
| `last_login_time` | `TIMESTAMP` | `NULL` | 最后登录时间 |
| `created_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

**建表语句**:
```sql
CREATE TABLE `administrators` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码',
  `real_name` VARCHAR(50) COMMENT '真实姓名',
  `phone` VARCHAR(20) COMMENT '联系电话',
  `email` VARCHAR(100) COMMENT '邮箱',
  `role` VARCHAR(30) DEFAULT 'operator' COMMENT '角色(super_admin/operator)',
  `status` TINYINT DEFAULT 1 COMMENT '状态(0:禁用,1:启用)',
  `last_login_time` TIMESTAMP NULL COMMENT '最后登录时间',
  `created_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 3.13 系统配置表 (system_configs)

| 字段名 | 数据类型 | 约束 | 描述 |
| :--- | :--- | :--- | :--- |
| `id` | `INT` | `PRIMARY KEY AUTO_INCREMENT` | 配置ID |
| `key` | `VARCHAR(50)` | `NOT NULL UNIQUE` | 配置键 |
| `value` | `TEXT` | `NOT NULL` | 配置值 |
| `description` | `VARCHAR(255)` | | 配置描述 |
| `type` | `VARCHAR(30)` | | 配置类型 |
| `status` | `TINYINT` | `DEFAULT 1` | 状态(0:禁用,1:启用) |
| `created_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `updated_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

**建表语句**:
```sql
CREATE TABLE `system_configs` (
  `id` INT PRIMARY KEY AUTO_INCREMENT,
  `key` VARCHAR(50) NOT NULL UNIQUE COMMENT '配置键',
  `value` TEXT NOT NULL COMMENT '配置值',
  `description` VARCHAR(255) COMMENT '配置描述',
  `type` VARCHAR(30) COMMENT '配置类型',
  `status` TINYINT DEFAULT 1 COMMENT '状态(0:禁用,1:启用)',
  `created_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 3.14 日志表 (logs)

| 字段名 | 数据类型 | 约束 | 描述 |
| :--- | :--- | :--- | :--- |
| `id` | `BIGINT` | `PRIMARY KEY AUTO_INCREMENT` | 日志ID |
| `user_id` | `BIGINT` | | 用户ID |
| `admin_id` | `BIGINT` | | 管理员ID |
| `operation_type` | `VARCHAR(50)` | `NOT NULL` | 操作类型 |
| `operation_detail` | `TEXT` | `NOT NULL` | 操作详情 |
| `ip_address` | `VARCHAR(50)` | | IP地址 |
| `user_agent` | `VARCHAR(255)` | | 用户代理 |
| `created_time` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | 创建时间 |

**建表语句**:
```sql
CREATE TABLE `logs` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `user_id` BIGINT COMMENT '用户ID',
  `admin_id` BIGINT COMMENT '管理员ID',
  `operation_type` VARCHAR(50) NOT NULL COMMENT '操作类型',
  `operation_detail` TEXT NOT NULL COMMENT '操作详情',
  `ip_address` VARCHAR(50) COMMENT 'IP地址',
  `user_agent` VARCHAR(255) COMMENT '用户代理',
  `created_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE SET NULL,
  FOREIGN KEY (`admin_id`) REFERENCES `administrators`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

## 4. 索引策略

### 4.1 主键索引
所有表的`id`字段均为主键，自动创建主键索引。

### 4.2 唯一索引
- `users(username, phone, email)`
- `orders(order_no)`
- `film_categories(name)`
- `film_category_relations(film_id, category_id)`
- `seats(hall_id, row_num, col_num)`
- `order_items(schedule_id, seat_id)`
- `refund_applications(order_id)`
- `administrators(username)`
- `system_configs(key)`

### 4.3 普通索引

| 表名 | 索引字段 | 索引类型 | 用途 |
| :--- | :--- | :--- | :--- |
| `users` | `status, created_time` | 普通索引 | 快速查询用户状态和创建时间 |
| `films` | `status, release_date, rating` | 普通索引 | 快速查询影片状态和排序 |
| `cinemas` | `city, district, status` | 普通索引 | 快速按城市区域查询影院 |
| `halls` | `cinema_id, status` | 普通索引 | 快速查询影院的影厅 |
| `schedules` | `cinema_id, film_id, start_time, status` | 普通索引 | 快速查询排片信息 |
| `orders` | `user_id, status, created_time` | 普通索引 | 快速查询用户订单和订单状态 |
| `refund_applications` | `user_id, status` | 普通索引 | 快速查询用户退票申请 |

### 4.4 复合索引

| 表名 | 复合索引字段 | 用途 |
| :--- | :--- | :--- |
| `schedules` | `cinema_id, film_id, start_time` | 快速查询特定影院特定影片的排片 |
| `schedules` | `film_id, start_time, status` | 快速查询特定影片的有效排片 |
| `orders` | `user_id, status, created_time` | 快速查询用户特定状态的订单 |
| `order_items` | `order_id, schedule_id` | 快速查询订单中的座位信息 |

### 4.5 全文索引
- `films(title, director, actors, description)` - 用于影片模糊搜索
- `cinemas(name, address)` - 用于影院名称和地址搜索

**创建全文索引语句**:
```sql
ALTER TABLE `films` ADD FULLTEXT INDEX `ft_film_search` (`title`, `director`, `actors`, `description`);
ALTER TABLE `cinemas` ADD FULLTEXT INDEX `ft_cinema_search` (`name`, `address`);
```

## 5. 存储过程和触发器

### 5.1 存储过程

#### 5.1.1 创建订单
```sql
DELIMITER //
CREATE PROCEDURE `create_order`(
    IN p_user_id BIGINT,
    IN p_schedule_id BIGINT,
    IN p_seat_ids JSON,
    IN p_payment_amount DECIMAL(10,2),
    OUT p_order_id BIGINT,
    OUT p_order_no VARCHAR(32)
)
BEGIN
    DECLARE v_order_no VARCHAR(32);
    DECLARE v_total_amount DECIMAL(10,2);
    DECLARE v_price DECIMAL(10,2);
    DECLARE v_schedule_status TINYINT;
    DECLARE v_film_id BIGINT;
    DECLARE v_hall_id BIGINT;
    DECLARE v_seat_id BIGINT;
    DECLARE v_seat_code VARCHAR(10);
    DECLARE v_i INT DEFAULT 0;
    DECLARE v_seat_count INT;
    
    -- 生成订单号
    SET v_order_no = CONCAT('ORD', DATE_FORMAT(NOW(), '%Y%m%d%H%i%s'), LPAD(FLOOR(RAND()*10000), 4, '0'));
    
    -- 检查排片状态
    SELECT `status`, `price`, `film_id`, `hall_id` INTO v_schedule_status, v_price, v_film_id, v_hall_id
    FROM `schedules` WHERE `id` = p_schedule_id;
    
    IF v_schedule_status != 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '排片已取消或不存在';
    END IF;
    
    -- 计算座位数和总金额
    SET v_seat_count = JSON_LENGTH(p_seat_ids);
    SET v_total_amount = v_price * v_seat_count;
    
    -- 开始事务
    START TRANSACTION;
    
    -- 创建订单
    INSERT INTO `orders` (
        `order_no`, `user_id`, `schedule_id`, `total_amount`, 
        `payment_amount`, `discount_amount`, `expire_time`, `refundable`
    ) VALUES (
        v_order_no, p_user_id, p_schedule_id, v_total_amount, 
        p_payment_amount, v_total_amount - p_payment_amount, 
        DATE_ADD(NOW(), INTERVAL 30 MINUTE), 1
    );
    
    SET p_order_id = LAST_INSERT_ID();
    SET p_order_no = v_order_no;
    
    -- 插入订单详情
    WHILE v_i < v_seat_count DO
        SET v_seat_id = JSON_UNQUOTE(JSON_EXTRACT(p_seat_ids, CONCAT('$[', v_i, ']')));
        
        -- 检查座位是否存在
        SELECT `seat_code` INTO v_seat_code
        FROM `seats` WHERE `id` = v_seat_id AND `hall_id` = v_hall_id;
        
        IF v_seat_code IS NULL THEN
            ROLLBACK;
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '座位不存在或不属于该影厅';
        END IF;
        
        -- 插入订单详情
        INSERT INTO `order_items` (
            `order_id`, `schedule_id`, `seat_id`, `seat_code`, `price`
        ) VALUES (
            p_order_id, p_schedule_id, v_seat_id, v_seat_code, v_price
        );
        
        SET v_i = v_i + 1;
    END WHILE;
    
    -- 更新排片已售座位数和剩余座位数
    UPDATE `schedules` 
    SET `booked_seats` = `booked_seats` + v_seat_count, 
        `remaining_seats` = `remaining_seats` - v_seat_count
    WHERE `id` = p_schedule_id;
    
    COMMIT;
END //
DELIMITER ;
```

#### 5.1.2 处理支付
```sql
DELIMITER //
CREATE PROCEDURE `process_payment`(
    IN p_order_id BIGINT,
    IN p_payment_method VARCHAR(20),
    OUT p_result INT
)
BEGIN
    DECLARE v_order_status TINYINT;
    DECLARE v_expire_time TIMESTAMP;
    DECLARE v_schedule_id BIGINT;
    
    -- 检查订单状态
    SELECT `status`, `expire_time`, `schedule_id` INTO v_order_status, v_expire_time, v_schedule_id
    FROM `orders` WHERE `id` = p_order_id;
    
    IF v_order_status != 0 THEN
        SET p_result = 0;
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '订单状态错误，无法支付';
    END IF;
    
    IF NOW() > v_expire_time THEN
        -- 订单已过期，更新为取消状态
        UPDATE `orders` SET `status` = 2 WHERE `id` = p_order_id;
        SET p_result = 0;
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '订单已过期';
    END IF;
    
    -- 开始事务
    START TRANSACTION;
    
    -- 更新订单状态
    UPDATE `orders` 
    SET `status` = 1, 
        `payment_method` = p_payment_method, 
        `payment_time` = NOW()
    WHERE `id` = p_order_id;
    
    -- 生成电子票二维码
    UPDATE `orders` 
    SET `ticket_qr_code` = CONCAT('QR_', `order_no`)
    WHERE `id` = p_order_id;
    
    COMMIT;
    SET p_result = 1;
END //
DELIMITER ;
```

#### 5.1.3 处理退票
```sql
DELIMITER //
CREATE PROCEDURE `process_refund`(
    IN p_refund_id BIGINT,
    IN p_status TINYINT,
    IN p_processor_id BIGINT,
    OUT p_result INT
)
BEGIN
    DECLARE v_order_id BIGINT;
    DECLARE v_order_status TINYINT;
    DECLARE v_refund_amount DECIMAL(10,2);
    DECLARE v_schedule_id BIGINT;
    DECLARE v_seat_count INT;
    
    -- 获取退票申请信息
    SELECT `order_id`, `refund_amount` INTO v_order_id, v_refund_amount
    FROM `refund_applications` WHERE `id` = p_refund_id;
    
    -- 检查订单状态
    SELECT `status`, `schedule_id` INTO v_order_status, v_schedule_id
    FROM `orders` WHERE `id` = v_order_id;
    
    IF v_order_status != 1 THEN
        SET p_result = 0;
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '订单状态错误，无法退票';
    END IF;
    
    -- 开始事务
    START TRANSACTION;
    
    -- 更新退票申请状态
    UPDATE `refund_applications` 
    SET `status` = p_status, 
        `processed_time` = NOW(), 
        `processor_id` = p_processor_id
    WHERE `id` = p_refund_id;
    
    IF p_status = 1 THEN
        -- 批准退票
        -- 更新订单状态
        UPDATE `orders` SET `status` = 3 WHERE `id` = v_order_id;
        
        -- 计算退票座位数
        SELECT COUNT(*) INTO v_seat_count FROM `order_items` WHERE `order_id` = v_order_id;
        
        -- 更新排片座位状态
        UPDATE `schedules` 
        SET `booked_seats` = `booked_seats` - v_seat_count, 
            `remaining_seats` = `remaining_seats` + v_seat_count
        WHERE `id` = v_schedule_id;
        
        -- 释放座位
        DELETE FROM `order_items` WHERE `order_id` = v_order_id;
    END IF;
    
    COMMIT;
    SET p_result = 1;
END //
DELIMITER ;
```

### 5.2 触发器

#### 5.2.1 影厅数量更新触发器
```sql
DELIMITER //
CREATE TRIGGER `update_cinema_hall_count`
AFTER INSERT ON `halls`
FOR EACH ROW
BEGIN
    UPDATE `cinemas` 
    SET `hall_count` = `hall_count` + 1 
    WHERE `id` = NEW.cinema_id;
END //
DELIMITER ;

DELIMITER //
CREATE TRIGGER `decrease_cinema_hall_count`
AFTER DELETE ON `halls`
FOR EACH ROW
BEGIN
    UPDATE `cinemas` 
    SET `hall_count` = `hall_count` - 1 
    WHERE `id` = OLD.cinema_id;
END //
DELIMITER ;
```

#### 5.2.2 订单过期触发器
```sql
DELIMITER //
CREATE EVENT `check_order_expiry`
ON SCHEDULE EVERY 1 MINUTE
DO
BEGIN
    UPDATE `orders` 
    SET `status` = 2 
    WHERE `status` = 0 AND `expire_time` < NOW();
END //
DELIMITER ;
```

#### 5.2.3 座位状态更新触发器
```sql
DELIMITER //
CREATE TRIGGER `update_schedule_seats`
AFTER INSERT ON `order_items`
FOR EACH ROW
BEGIN
    UPDATE `schedules` 
    SET `booked_seats` = `booked_seats` + 1, 
        `remaining_seats` = `remaining_seats` - 1 
    WHERE `id` = NEW.schedule_id;
END //
DELIMITER ;

DELIMITER //
CREATE TRIGGER `revert_schedule_seats`
AFTER DELETE ON `order_items`
FOR EACH ROW
BEGIN
    UPDATE `schedules` 
    SET `booked_seats` = `booked_seats` - 1, 
        `remaining_seats` = `remaining_seats` + 1 
    WHERE `id` = OLD.schedule_id;
END //
DELIMITER ;
```

## 6. 视图设计

### 6.1 影片排片视图 (v_film_schedules)
```sql
CREATE VIEW `v_film_schedules` AS
SELECT 
    s.`id` AS schedule_id,
    s.`cinema_id`,
    c.`name` AS cinema_name,
    s.`hall_id`,
    h.`name` AS hall_name,
    s.`film_id`,
    f.`title` AS film_title,
    f.`poster_url`,
    s.`start_time`,
    s.`end_time`,
    s.`price`,
    s.`booked_seats`,
    s.`remaining_seats`,
    s.`status`
FROM `schedules` s
JOIN `cinemas` c ON s.`cinema_id` = c.`id`
JOIN `halls` h ON s.`hall_id` = h.`id`
JOIN `films` f ON s.`film_id` = f.`id`;
```

### 6.2 订单详情视图 (v_order_details)
```sql
CREATE VIEW `v_order_details` AS
SELECT 
    o.`id` AS order_id,
    o.`order_no`,
    o.`user_id`,
    u.`nickname` AS user_name,
    o.`schedule_id`,
    f.`title` AS film_title,
    c.`name` AS cinema_name,
    h.`name` AS hall_name,
    s.`start_time`,
    s.`end_time`,
    o.`total_amount`,
    o.`payment_amount`,
    o.`discount_amount`,
    o.`status` AS order_status,
    o.`payment_method`,
    o.`payment_time`,
    o.`ticket_qr_code`,
    o.`refundable`,
    o.`created_time`
FROM `orders` o
JOIN `users` u ON o.`user_id` = u.`id`
JOIN `schedules` s ON o.`schedule_id` = s.`id`
JOIN `films` f ON s.`film_id` = f.`id`
JOIN `cinemas` c ON s.`cinema_id` = c.`id`
JOIN `halls` h ON s.`hall_id` = h.`id`;
```

### 6.3 影院影厅视图 (v_cinema_halls)
```sql
CREATE VIEW `v_cinema_halls` AS
SELECT 
    c.`id` AS cinema_id,
    c.`name` AS cinema_name,
    c.`address`,
    c.`phone`,
    c.`city`,
    c.`district`,
    c.`status` AS cinema_status,
    h.`id` AS hall_id,
    h.`name` AS hall_name,
    h.`total_seats`,
    h.`type` AS hall_type,
    h.`facilities` AS hall_facilities,
    h.`status` AS hall_status
FROM `cinemas` c
JOIN `halls` h ON c.`id` = h.`cinema_id`;
```

### 6.4 票房统计视图 (v_box_office_stats)
```sql
CREATE VIEW `v_box_office_stats` AS
SELECT 
    DATE(o.`payment_time`) AS date,
    f.`id` AS film_id,
    f.`title` AS film_title,
    COUNT(DISTINCT o.`id`) AS order_count,
    COUNT(oi.`id`) AS ticket_count,
    SUM(o.`payment_amount`) AS box_office,
    ROUND(AVG(o.`payment_amount`), 2) AS avg_ticket_price
FROM `orders` o
JOIN `order_items` oi ON o.`id` = oi.`order_id`
JOIN `schedules` s ON o.`schedule_id` = s.`id`
JOIN `films` f ON s.`film_id` = f.`id`
WHERE o.`status` = 1 AND o.`payment_time` IS NOT NULL
GROUP BY DATE(o.`payment_time`), f.`id`, f.`title`
ORDER BY date DESC, box_office DESC;
```

## 7. 总结

本MySQL数据库设计文档基于电影票务系统的功能需求，提供了一个全面、详细的数据库设计方案。该设计方案：

- **结构完整**: 包含了系统所需的所有核心数据表和辅助数据表
- **关系清晰**: 表之间的关系设计合理，数据流向明确
- **性能优化**: 采用了多种性能优化策略，确保系统高效运行
- **安全可靠**: 提供了全面的安全措施，保护数据安全
- **可扩展性**: 设计具有良好的可扩展性，支持系统未来功能扩展

通过本设计方案的实施，电影票务系统将拥有一个高效、可靠、安全的数据库基础，为系统的稳定运行和功能扩展提供有力支持。