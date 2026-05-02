package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.dto.ScheduleSeatDTO;
import com.movie.entity.Halls;
import com.movie.entity.OrderItems;
import com.movie.entity.Schedules;
import com.movie.entity.Seats;
import com.movie.mapper.HallsMapper;
import com.movie.mapper.OrderItemsMapper;
import com.movie.mapper.SchedulesMapper;
import com.movie.mapper.SeatsMapper;
import com.movie.service.SchedulesService;
import com.movie.service.SeatStatusNotificationService;
import com.movie.service.SeatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SeatsServiceImpl extends ServiceImpl<SeatsMapper, Seats> implements SeatsService {

    @Autowired
    private SchedulesService schedulesService;

    @Autowired
    private SchedulesMapper schedulesMapper;

    @Autowired
    private HallsMapper hallsMapper;

    @Autowired
    private OrderItemsMapper orderItemsMapper;

    @Autowired
    @Lazy
    private SeatStatusNotificationService notificationService;

    private static final Map<Integer, BigDecimal> SEAT_TYPE_MULTIPLIERS = new HashMap<>();
    static {
        SEAT_TYPE_MULTIPLIERS.put(1, BigDecimal.ONE);
        SEAT_TYPE_MULTIPLIERS.put(2, new BigDecimal("1.5"));
        SEAT_TYPE_MULTIPLIERS.put(3, new BigDecimal("2.0"));
    }

    private static final Map<Integer, String> SEAT_TYPE_NAMES = new HashMap<>();
    static {
        SEAT_TYPE_NAMES.put(1, "普通座");
        SEAT_TYPE_NAMES.put(2, "情侣座");
        SEAT_TYPE_NAMES.put(3, "VIP座");
    }

    @Override
    public IPage<Seats> getSeatsList(Page<Seats> page, Long hallId, Integer type, Integer status) {
        LambdaQueryWrapper<Seats> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(hallId != null, Seats::getHallId, hallId)
                .eq(type != null, Seats::getType, type)
                .eq(status != null, Seats::getStatus, status)
                .orderByAsc(Seats::getRowNum)
                .orderByAsc(Seats::getColNum);
        return page(page, queryWrapper);
    }

    @Override
    public Seats getSeatById(Long id) {
        return getById(id);
    }

    @Override
    public List<Seats> getSeatsByHallId(Long hallId) {
        LambdaQueryWrapper<Seats> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Seats::getHallId, hallId)
                .orderByAsc(Seats::getRowNum)
                .orderByAsc(Seats::getColNum);
        return list(queryWrapper);
    }

    @Override
    public List<Seats> getSeatsByIds(List<Long> seatIds) {
        return listByIds(seatIds);
    }

    @Override
    public void addSeat(Seats seat) {
        seat.setCreatedTime(LocalDateTime.now());
        seat.setUpdatedTime(LocalDateTime.now());
        seat.setStatus(1);
        save(seat);
    }

    @Override
    public void updateSeat(Seats seat) {
        seat.setUpdatedTime(LocalDateTime.now());
        updateById(seat);
    }

    @Override
    public void deleteSeat(Long id) {
        removeById(id);
    }

    @Override
    public void updateSeatStatus(Long id, Integer status) {
        Seats seat = new Seats();
        seat.setId(id);
        seat.setStatus(status);
        seat.setUpdatedTime(LocalDateTime.now());
        updateById(seat);
    }

    @Override
    public void lockSeats(List<Long> seatIds) {
        LambdaUpdateWrapper<Seats> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(Seats::getId, seatIds)
                .eq(Seats::getStatus, 1)
                .set(Seats::getStatus, 2)
                .set(Seats::getUpdatedTime, LocalDateTime.now());
        update(updateWrapper);
    }

    @Override
    public boolean checkSeatsAvailable(List<Long> seatIds) {
        LambdaQueryWrapper<Seats> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(Seats::getId, seatIds)
                .eq(Seats::getStatus, 1);
        return count(queryWrapper) == seatIds.size();
    }

    @Override
    public List<ScheduleSeatDTO> getScheduleSeats(Long scheduleId) {
        Schedules schedule = schedulesService.getScheduleById(scheduleId);
        if (schedule == null) {
            return Collections.emptyList();
        }

        List<Seats> hallSeats = getSeatsByHallId(schedule.getHallId());

        LambdaQueryWrapper<OrderItems> itemQuery = new LambdaQueryWrapper<>();
        itemQuery.eq(OrderItems::getScheduleId, scheduleId);
        List<OrderItems> bookedItems = orderItemsMapper.selectList(itemQuery);

        Set<Long> bookedSeatIds = bookedItems.stream()
                .map(OrderItems::getSeatId)
                .collect(Collectors.toSet());

        BigDecimal basePrice = schedule.getPrice();

        return hallSeats.stream().map(seat -> {
            ScheduleSeatDTO dto = new ScheduleSeatDTO();
            dto.setId(seat.getId());
            dto.setHallId(seat.getHallId());
            dto.setRowNum(seat.getRowNum());
            dto.setColNum(seat.getColNum());
            dto.setSeatCode(seat.getSeatCode());
            dto.setType(seat.getType());

            if (seat.getStatus() == 0) {
                dto.setStatus(0);
            } else if (bookedSeatIds.contains(seat.getId())) {
                dto.setStatus(3);
            } else {
                dto.setStatus(1);
            }

            BigDecimal multiplier = SEAT_TYPE_MULTIPLIERS.getOrDefault(seat.getType(), BigDecimal.ONE);
            dto.setPrice(basePrice.multiply(multiplier).setScale(2, BigDecimal.ROUND_HALF_UP));
            dto.setIsSelected(false);

            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public boolean lockSeatsWithOptimisticLock(List<Long> seatIds, Long scheduleId) {
        Schedules schedule = schedulesService.getScheduleById(scheduleId);
        if (schedule == null) {
            return false;
        }

        List<Seats> seats = getSeatsByHallId(schedule.getHallId());
        Map<Long, Seats> seatMap = seats.stream()
                .collect(Collectors.toMap(Seats::getId, s -> s));

        for (Long seatId : seatIds) {
            Seats seat = seatMap.get(seatId);
            if (seat == null || seat.getStatus() == 0) {
                return false;
            }
        }

        LambdaQueryWrapper<OrderItems> itemQuery = new LambdaQueryWrapper<>();
        itemQuery.eq(OrderItems::getScheduleId, scheduleId)
                .in(OrderItems::getSeatId, seatIds);
        long bookedCount = orderItemsMapper.selectCount(itemQuery);
        if (bookedCount > 0) {
            return false;
        }

        if (notificationService != null) {
            notificationService.notifySeatsLocked(scheduleId, seatIds);
        }
        
        return true;
    }

    @Override
    public void unlockSeats(List<Long> seatIds) {
        LambdaUpdateWrapper<Seats> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(Seats::getId, seatIds)
                .set(Seats::getStatus, 1)
                .set(Seats::getUpdatedTime, LocalDateTime.now());
        update(updateWrapper);
    }

    public static Map<Integer, BigDecimal> getSeatTypeMultipliers() {
        return SEAT_TYPE_MULTIPLIERS;
    }

    public static Map<Integer, String> getSeatTypeNames() {
        return SEAT_TYPE_NAMES;
    }

    @Override
    public void generateSeatsForHall(Long hallId, Integer rowCount, Integer colCount) {
        if (hallId == null || rowCount == null || colCount == null) {
            return;
        }

        LambdaQueryWrapper<Seats> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Seats::getHallId, hallId);
        if (count(queryWrapper) > 0) {
            return;
        }

        List<Seats> seatsToSave = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (int row = 1; row <= rowCount; row++) {
            for (int col = 1; col <= colCount; col++) {
                Seats seat = new Seats();
                seat.setHallId(hallId);
                seat.setRowNum(row);
                seat.setColNum(col);
                seat.setSeatCode(generateSeatCode(row, col));
                seat.setType(determineSeatType(row, rowCount, col, colCount));
                seat.setStatus(1);
                seat.setCreatedTime(now);
                seat.setUpdatedTime(now);
                seatsToSave.add(seat);
            }
        }

        saveBatch(seatsToSave);
    }

    private String generateSeatCode(int row, int col) {
        char rowChar = (char) ('A' + row - 1);
        return rowChar + String.valueOf(col);
    }

    private Integer determineSeatType(int row, int rowCount, int col, int colCount) {
        int middleRowStart = rowCount / 3 + 1;
        int middleRowEnd = rowCount * 2 / 3;
        int middleColStart = colCount / 4 + 1;
        int middleColEnd = colCount * 3 / 4;

        if (row >= middleRowStart && row <= middleRowEnd 
            && col >= middleColStart && col <= middleColEnd) {
            return 3;
        }

        if (colCount >= 2 && (col == 1 || col == colCount)) {
            return 2;
        }

        return 1;
    }

    @Override
    public boolean hasBookedSeats(Long hallId) {
        if (hallId == null) {
            return false;
        }

        LambdaQueryWrapper<Schedules> scheduleQuery = new LambdaQueryWrapper<>();
        scheduleQuery.eq(Schedules::getHallId, hallId);
        List<Schedules> schedules = schedulesMapper.selectList(scheduleQuery);

        if (schedules.isEmpty()) {
            return false;
        }

        List<Long> scheduleIds = schedules.stream()
                .map(Schedules::getId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<OrderItems> itemQuery = new LambdaQueryWrapper<>();
        itemQuery.in(OrderItems::getScheduleId, scheduleIds);
        long bookedCount = orderItemsMapper.selectCount(itemQuery);

        return bookedCount > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean regenerateSeatsForHall(Long hallId, Integer rowCount, Integer colCount) {
        if (hallId == null || rowCount == null || colCount == null) {
            return false;
        }

        if (hasBookedSeats(hallId)) {
            return false;
        }

        LambdaQueryWrapper<Seats> deleteQuery = new LambdaQueryWrapper<>();
        deleteQuery.eq(Seats::getHallId, hallId);
        remove(deleteQuery);

        List<Seats> seatsToSave = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (int row = 1; row <= rowCount; row++) {
            for (int col = 1; col <= colCount; col++) {
                Seats seat = new Seats();
                seat.setHallId(hallId);
                seat.setRowNum(row);
                seat.setColNum(col);
                seat.setSeatCode(generateSeatCode(row, col));
                seat.setType(determineSeatType(row, rowCount, col, colCount));
                seat.setStatus(1);
                seat.setCreatedTime(now);
                seat.setUpdatedTime(now);
                seatsToSave.add(seat);
            }
        }

        saveBatch(seatsToSave);

        int newTotalSeats = rowCount * colCount;

        Halls hall = new Halls();
        hall.setId(hallId);
        hall.setTotalSeats(newTotalSeats);
        hall.setRowCount(rowCount);
        hall.setColCount(colCount);
        hall.setUpdatedTime(now);
        hallsMapper.updateById(hall);

        LambdaQueryWrapper<Schedules> scheduleQuery = new LambdaQueryWrapper<>();
        scheduleQuery.eq(Schedules::getHallId, hallId);
        List<Schedules> schedules = schedulesMapper.selectList(scheduleQuery);

        for (Schedules schedule : schedules) {
            LambdaQueryWrapper<OrderItems> itemQuery = new LambdaQueryWrapper<>();
            itemQuery.eq(OrderItems::getScheduleId, schedule.getId());
            long bookedCount = orderItemsMapper.selectCount(itemQuery);

            Schedules updateSchedule = new Schedules();
            updateSchedule.setId(schedule.getId());
            updateSchedule.setRemainingSeats(newTotalSeats - (int) bookedCount);
            updateSchedule.setUpdatedTime(now);
            schedulesMapper.updateById(updateSchedule);
        }

        return true;
    }
}
