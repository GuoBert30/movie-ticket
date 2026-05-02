package com.movie.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.dto.ScheduleSeatDTO;
import com.movie.entity.Seats;

import java.util.List;

public interface SeatsService {

    IPage<Seats> getSeatsList(Page<Seats> page, Long hallId, Integer type, Integer status);

    Seats getSeatById(Long id);

    List<Seats> getSeatsByHallId(Long hallId);

    List<Seats> getSeatsByIds(List<Long> seatIds);

    void addSeat(Seats seat);

    void updateSeat(Seats seat);

    void deleteSeat(Long id);

    void updateSeatStatus(Long id, Integer status);

    void lockSeats(List<Long> seatIds);

    void unlockSeats(List<Long> seatIds);

    boolean checkSeatsAvailable(List<Long> seatIds);

    List<ScheduleSeatDTO> getScheduleSeats(Long scheduleId);

    boolean lockSeatsWithOptimisticLock(List<Long> seatIds, Long scheduleId);

    void generateSeatsForHall(Long hallId, Integer rowCount, Integer colCount);

    boolean regenerateSeatsForHall(Long hallId, Integer rowCount, Integer colCount);

    boolean hasBookedSeats(Long hallId);
}
