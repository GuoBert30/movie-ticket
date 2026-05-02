package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.entity.Cinemas;
import com.movie.entity.Halls;
import com.movie.mapper.CinemasMapper;
import com.movie.mapper.HallsMapper;
import com.movie.service.CinemasService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CinemasServiceImpl extends ServiceImpl<CinemasMapper, Cinemas> implements CinemasService {

    @Autowired
    private HallsMapper hallsMapper;

    @Override
    public IPage<Cinemas> getCinemasList(Page<Cinemas> page, String name, String city, String district, Integer status) {
        LambdaQueryWrapper<Cinemas> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(status != null, Cinemas::getStatus, status)
                .like(StringUtils.hasText(name), Cinemas::getName, name)
                .like(StringUtils.hasText(city), Cinemas::getCity, city)
                .like(StringUtils.hasText(district), Cinemas::getDistrict, district)
                .orderByDesc(Cinemas::getCreatedTime);
        return page(page, queryWrapper);
    }

    @Override
    public Cinemas getCinemaById(Long id) {
        Cinemas cinema = getById(id);
        if (cinema != null) {
            LambdaQueryWrapper<Halls> hallWrapper = new LambdaQueryWrapper<>();
            hallWrapper.eq(Halls::getCinemaId, id)
                    .eq(Halls::getStatus, 1)
                    .orderByAsc(Halls::getName);
            List<Halls> halls = hallsMapper.selectList(hallWrapper);
            cinema.setHalls(halls);
        }
        return cinema;
    }

    @Override
    public void addCinema(Cinemas cinema) {
        cinema.setCreatedTime(LocalDateTime.now());
        cinema.setUpdatedTime(LocalDateTime.now());
        cinema.setStatus(1);
        cinema.setHallCount(0);
        save(cinema);
    }

    @Override
    public void updateCinema(Cinemas cinema) {
        cinema.setUpdatedTime(LocalDateTime.now());
        updateById(cinema);
    }

    @Override
    public void deleteCinema(Long id) {
        removeById(id);
    }

    @Override
    public void updateCinemaStatus(Long id, Integer status) {
        Cinemas cinema = new Cinemas();
        cinema.setId(id);
        cinema.setStatus(status);
        cinema.setUpdatedTime(LocalDateTime.now());
        updateById(cinema);
    }

    @Override
    public List<String> getAllCities() {
        return baseMapper.getAllCities();
    }

    @Override
    public List<String> getDistrictsByCity(String city) {
        return baseMapper.getDistrictsByCity(city);
    }
}
