package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.entity.Halls;
import com.movie.mapper.HallsMapper;
import com.movie.service.HallsService;
import com.movie.service.SeatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HallsServiceImpl extends ServiceImpl<HallsMapper, Halls> implements HallsService {

    @Autowired
    private SeatsService seatsService;

    @Override
    public IPage<Halls> getHallsList(Page<Halls> page, Long cinemaId, String name, Integer status) {
        LambdaQueryWrapper<Halls> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(cinemaId != null, Halls::getCinemaId, cinemaId)
                .eq(status != null, Halls::getStatus, status)
                .like(StringUtils.hasText(name), Halls::getName, name)
                .orderByDesc(Halls::getCreatedTime);
        return page(page, queryWrapper);
    }

    @Override
    public Halls getHallById(Long id) {
        return getById(id);
    }

    @Override
    public List<Halls> getHallsByCinemaId(Long cinemaId) {
        LambdaQueryWrapper<Halls> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Halls::getCinemaId, cinemaId)
                .eq(Halls::getStatus, 1)
                .orderByAsc(Halls::getName);
        return list(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addHall(Halls hall) {
        hall.setCreatedTime(LocalDateTime.now());
        hall.setUpdatedTime(LocalDateTime.now());
        hall.setStatus(1);
        if (hall.getTotalSeats() == null && hall.getRowCount() != null && hall.getColCount() != null) {
            hall.setTotalSeats(hall.getRowCount() * hall.getColCount());
        }
        save(hall);
        
        if (hall.getRowCount() != null && hall.getColCount() != null) {
            seatsService.generateSeatsForHall(hall.getId(), hall.getRowCount(), hall.getColCount());
        }
    }

    @Override
    public void updateHall(Halls hall) {
        hall.setUpdatedTime(LocalDateTime.now());
        updateById(hall);
    }

    @Override
    public void deleteHall(Long id) {
        removeById(id);
    }

    @Override
    public void updateHallStatus(Long id, Integer status) {
        Halls hall = new Halls();
        hall.setId(id);
        hall.setStatus(status);
        hall.setUpdatedTime(LocalDateTime.now());
        updateById(hall);
    }

    @Override
    public void generateSeats(Long id) {
        Halls hall = getById(id);
        if (hall == null) {
            throw new RuntimeException("影厅不存在");
        }
        if (hall.getRowCount() == null || hall.getColCount() == null) {
            throw new RuntimeException("影厅行列数未设置，请先编辑影厅信息");
        }
        seatsService.generateSeatsForHall(id, hall.getRowCount(), hall.getColCount());
    }

    @Override
    public boolean regenerateSeats(Long id) {
        Halls hall = getById(id);
        if (hall == null) {
            throw new RuntimeException("影厅不存在");
        }
        if (hall.getRowCount() == null || hall.getColCount() == null) {
            throw new RuntimeException("影厅行列数未设置，请先编辑影厅信息");
        }
        return seatsService.regenerateSeatsForHall(id, hall.getRowCount(), hall.getColCount());
    }

    @Override
    public boolean hasBookedSeats(Long id) {
        return seatsService.hasBookedSeats(id);
    }
}
