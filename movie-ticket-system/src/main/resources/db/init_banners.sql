-- 创建轮播图表
CREATE TABLE IF NOT EXISTS `banners` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title` VARCHAR(100) NOT NULL COMMENT '标题',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '描述',
    `image_url` VARCHAR(500) NOT NULL COMMENT '图片URL',
    `link_url` VARCHAR(500) DEFAULT NULL COMMENT '跳转链接',
    `film_id` BIGINT DEFAULT NULL COMMENT '关联影片ID',
    `sort` INT DEFAULT 0 COMMENT '排序值（越小越靠前）',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1-启用，0-禁用',
    `created_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_status_sort` (`status`, `sort`),
    KEY `idx_film_id` (`film_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='轮播图表';

-- 插入示例数据
INSERT INTO `banners` (`title`, `description`, `image_url`, `film_id`, `sort`, `status`) VALUES
('热门大片推荐', '最新上映的热门影片，精彩不容错过', 'https://picsum.photos/1200/400?random=1', 1, 1, 1),
('经典影片回顾', '重温经典，感受电影魅力', 'https://picsum.photos/1200/400?random=2', 2, 2, 1),
('即将上映', '抢先了解即将上映的精彩影片', 'https://picsum.photos/1200/400?random=3', 3, 3, 1);
