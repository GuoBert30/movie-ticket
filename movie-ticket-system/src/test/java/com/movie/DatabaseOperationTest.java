package com.movie;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movie.entity.Users;
import com.movie.mapper.UsersMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class DatabaseOperationTest {

    @Autowired
    private UsersMapper usersMapper;

    @Test
    public void testInsertUser() {
        Users user = new Users();
        user.setUsername("dbtest");
        user.setPassword("password123");
        user.setNickname("数据库测试");
        
        int result = usersMapper.insert(user);
        assertTrue(result > 0);
        assertNotNull(user.getId());
    }

    @Test
    public void testSelectUser() {
        Users user = usersMapper.selectOne(
            new LambdaQueryWrapper<Users>()
                    .eq(Users::getUsername, "dbtest")
        );
        assertNotNull(user);
    }

    @Test
    public void testUpdateUser() {
        Users user = usersMapper.selectOne(
            new LambdaQueryWrapper<Users>()
                    .eq(Users::getUsername, "dbtest")
        );
        assertNotNull(user);
        
        user.setNickname("更新后的昵称");
        int result = usersMapper.updateById(user);
        assertTrue(result > 0);
    }

    @Test
    public void testDeleteUser() {
        Users user = usersMapper.selectOne(
            new LambdaQueryWrapper<Users>()
                    .eq(Users::getUsername, "dbtest")
        );
        assertNotNull(user);
        
        int result = usersMapper.deleteById(user.getId());
        assertTrue(result > 0);
    }

    @Test
    public void testQueryWithPagination() {
        LambdaQueryWrapper<Users> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Users::getCreatedTime);
        wrapper.last("LIMIT 10");
        
        usersMapper.selectList(wrapper);
    }
}
