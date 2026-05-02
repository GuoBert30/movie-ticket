package com.movie.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.entity.Films;

public interface FilmsService {

    IPage<Films> getFilmsList(Page<Films> page, String title, String type, Integer status, Integer year, String country);

    Films getFilmById(Long id);

    void addFilm(Films film);

    void updateFilm(Films film);

    void deleteFilm(Long id);

    void updateFilmStatus(Long id, Integer status);
}
