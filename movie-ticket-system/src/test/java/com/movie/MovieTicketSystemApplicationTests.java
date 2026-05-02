package com.movie;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@SpringBootTest
class MovieTicketSystemApplicationTests {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Test
    void contextLoads() {
    }

    @Test
    void testDataSource() throws SQLException {
        System.out.println("数据源类型: " + dataSource.getClass());
        Connection connection = dataSource.getConnection();
        System.out.println("数据库连接: " + connection);
        System.out.println("数据库连接成功!");
        connection.close();
    }

    @Test
    void testQuery() {
        String sql = "SELECT COUNT(*) FROM users";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        System.out.println("用户表记录数: " + count);
    }

    @Test
    void testRedisConnection() {
        redisTemplate.opsForValue().set("test", "hello redis");
        String value = (String) redisTemplate.opsForValue().get("test");
        System.out.println("Redis连接测试: " + value);
        System.out.println("Redis连接成功!");
    }
}
