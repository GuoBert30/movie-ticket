package com.movie;

import com.movie.entity.Films;
import com.movie.service.FilmsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class FilmsServiceTest {

    @Autowired
    private FilmsService filmsService;

    @Test
    public void testAddFilm() {
        Films film = new Films();
        film.setTitle("新影片");
        film.setDirector("新导演");
        film.setReleaseDate(LocalDate.now());
        film.setStatus(1);
        
        filmsService.addFilm(film);
    }

    @Test
    public void testGetFilmById() {
        Films film = filmsService.getFilmById(1L);
        assertNotNull(film);
    }

    @Test
    public void testUpdateFilm() {
        Films film = filmsService.getFilmById(1L);
        assertNotNull(film);
        
        film.setDescription("更新描述");
        filmsService.updateFilm(film);
    }

    @Test
    public void testDeleteFilm() {
        filmsService.deleteFilm(1L);
    }

    @Test
    public void testUpdateFilmStatus() {
        filmsService.updateFilmStatus(1L, 0);
    }
}
