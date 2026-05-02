package com.movie.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.entity.Halls;

import java.util.List;

public interface HallsService {

    IPage<Halls> getHallsList(Page<Halls> page, Long cinemaId, String name, Integer status);

    Halls getHallById(Long id);

    List<Halls> getHallsByCinemaId(Long cinemaId);

    void addHall(Halls hall);

    void updateHall(Halls hall);

    void deleteHall(Long id);

    void updateHallStatus(Long id, Integer status);

    void generateSeats(Long id);

    boolean regenerateSeats(Long id);

    boolean hasBookedSeats(Long id);
}
