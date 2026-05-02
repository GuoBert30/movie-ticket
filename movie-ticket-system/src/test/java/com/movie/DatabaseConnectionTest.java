package com.movie;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@SpringBootTest
class DatabaseConnectionTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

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
}
