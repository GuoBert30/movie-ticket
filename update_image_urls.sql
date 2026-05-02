-- 更新影片图片 URL 为有效的占位符图片
USE `movie_ticket_system`;

-- 更新影片海报 URL
UPDATE `films` SET `poster_url` = 'https://via.placeholder.com/300x450/667eea/ffffff?text=Poster' WHERE `poster_url` LIKE 'https://example.com/posters/%';

-- 更新影片封面 URL
UPDATE `films` SET `cover_url` = 'https://via.placeholder.com/1200x400/764ba2/ffffff?text=Cover' WHERE `cover_url` LIKE 'https://example.com/covers/%';

-- 更新影片预告片 URL（使用示例视频）
UPDATE `films` SET `trailer_url` = '' WHERE `trailer_url` LIKE 'https://example.com/trailers/%';

-- 更新用户头像 URL
UPDATE `users` SET `avatar` = 'https://via.placeholder.com/100x100/667eea/ffffff?text=Avatar' WHERE `avatar` LIKE 'https://example.com/avatars/%';

SELECT '图片 URL 更新完成!' AS message;
