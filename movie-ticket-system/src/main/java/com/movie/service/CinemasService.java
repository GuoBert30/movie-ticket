package com.movie.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.entity.Cinemas;

import java.util.List;

public interface CinemasService {

    IPage<Cinemas> getCinemasList(Page<Cinemas> page, String name, String city, String district, Integer status);

    Cinemas getCinemaById(Long id);

    void addCinema(Cinemas cinema);

    void updateCinema(Cinemas cinema);

    void deleteCinema(Long id);

    void updateCinemaStatus(Long id, Integer status);

    List<String> getAllCities();

    List<String> getDistrictsByCity(String city);
}
