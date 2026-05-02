package com.movie;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movie.entity.Films;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class FilmsMapperTest {

    @Autowired
    private BaseMapper<Films> filmsMapper;

    @Test
    public void testInsert() {
        Films film = new Films();
        film.setTitle("测试影片");
        film.setDirector("测试导演");
        film.setStatus(1);
        
        int result = filmsMapper.insert(film);
        assertTrue(result > 0);
        assertNotNull(film.getId());
    }

    @Test
    public void testSelectById() {
        Films film = filmsMapper.selectById(1L);
        assertNotNull(film);
        assertEquals("测试影片", film.getTitle());
    }

    @Test
    public void testUpdate() {
        Films film = filmsMapper.selectById(1L);
        assertNotNull(film);
        
        film.setDescription("更新后的描述");
        int result = filmsMapper.updateById(film);
        assertTrue(result > 0);
    }

    @Test
    public void testDelete() {
        int result = filmsMapper.deleteById(1L);
        assertTrue(result > 0);
    }
}
