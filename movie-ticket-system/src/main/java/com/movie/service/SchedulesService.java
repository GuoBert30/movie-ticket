package com.movie.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.dto.ScheduleDetailDTO;
import com.movie.dto.ScheduleListDTO;
import com.movie.entity.Schedules;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface SchedulesService {

    IPage<Schedules> getSchedulesList(Page<Schedules> page, Long cinemaId, Long filmId, Long hallId, Integer status);

    IPage<ScheduleListDTO> getSchedulesList(Page<Schedules> page, Long cinemaId, Long filmId, Long hallId, Integer status, LocalDate date);

    Schedules getScheduleById(Long id);

    ScheduleDetailDTO getScheduleDetail(Long id);

    List<Schedules> getSchedulesByFilmId(Long filmId);

    List<Schedules> getSchedulesByCinemaId(Long cinemaId);

    void addSchedule(Schedules schedule);

    void updateSchedule(Schedules schedule);

    void deleteSchedule(Long id);

    void updateScheduleStatus(Long id, Integer status);

    boolean checkScheduleConflict(Long hallId, LocalDateTime startTime, LocalDateTime endTime, Long excludeId);
}
