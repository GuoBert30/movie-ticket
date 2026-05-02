package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.entity.Films;
import com.movie.mapper.FilmsMapper;
import com.movie.service.FilmsService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class FilmsServiceImpl extends ServiceImpl<FilmsMapper, Films> implements FilmsService {

    @Override
    @Cacheable(value = "films", key = "#page.current + '-' + #page.size + '-' + #title + '-' + #type + '-' + #status + '-' + #year + '-' + #country")
    public IPage<Films> getFilmsList(Page<Films> page, String title, String type, Integer status, Integer year, String country) {
        LambdaQueryWrapper<Films> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(status != null, Films::getStatus, status)
                .like(StringUtils.hasText(title), Films::getTitle, title)
                .like(StringUtils.hasText(type), Films::getType, type)
                .eq(StringUtils.hasText(country), Films::getCountry, country)
                .apply(year != null, "YEAR(release_date) = {0}", year)
                .orderByDesc(Films::getRating)
                .orderByDesc(Films::getCreatedTime);
        return page(page, queryWrapper);
    }

    @Override
    @Cacheable(value = "films", key = "#id", unless = "#result == null")
    public Films getFilmById(Long id) {
        return getById(id);
    }

    @Override
    @CacheEvict(value = "films", allEntries = true)
    public void addFilm(Films film) {
        film.setCreatedTime(LocalDateTime.now());
        film.setUpdatedTime(LocalDateTime.now());
        film.setPlayCount(0);
        film.setStatus(1);
        save(film);
    }

    @Override
    @CacheEvict(value = "films", allEntries = true)
    public void updateFilm(Films film) {
        film.setUpdatedTime(LocalDateTime.now());
        updateById(film);
    }

    @Override
    @CacheEvict(value = "films", allEntries = true)
    public void deleteFilm(Long id) {
        removeById(id);
    }

    @Override
    @CacheEvict(value = "films", allEntries = true)
    public void updateFilmStatus(Long id, Integer status) {
        Films film = new Films();
        film.setId(id);
        film.setStatus(status);
        film.setUpdatedTime(LocalDateTime.now());
        updateById(film);
    }
}
