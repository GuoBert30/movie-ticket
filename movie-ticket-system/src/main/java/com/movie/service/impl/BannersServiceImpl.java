package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.entity.Banners;
import com.movie.mapper.BannersMapper;
import com.movie.service.BannersService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BannersServiceImpl extends ServiceImpl<BannersMapper, Banners> implements BannersService {

    @Override
    @Cacheable(value = "banners", key = "'active'")
    public List<Banners> getActiveBanners() {
        LambdaQueryWrapper<Banners> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Banners::getStatus, 1)
                .orderByAsc(Banners::getSort)
                .orderByDesc(Banners::getCreatedTime);
        return list(queryWrapper);
    }

    @Override
    public List<Banners> getAllBanners() {
        LambdaQueryWrapper<Banners> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(Banners::getSort)
                .orderByDesc(Banners::getCreatedTime);
        return list(queryWrapper);
    }

    @Override
    @Cacheable(value = "banners", key = "#id", unless = "#result == null")
    public Banners getBannerById(Long id) {
        return getById(id);
    }

    @Override
    @CacheEvict(value = "banners", allEntries = true)
    public void addBanner(Banners banner) {
        banner.setCreatedTime(LocalDateTime.now());
        banner.setUpdatedTime(LocalDateTime.now());
        if (banner.getStatus() == null) {
            banner.setStatus(1);
        }
        if (banner.getSort() == null) {
            banner.setSort(0);
        }
        save(banner);
    }

    @Override
    @CacheEvict(value = "banners", allEntries = true)
    public void updateBanner(Banners banner) {
        banner.setUpdatedTime(LocalDateTime.now());
        updateById(banner);
    }

    @Override
    @CacheEvict(value = "banners", allEntries = true)
    public void deleteBanner(Long id) {
        removeById(id);
    }

    @Override
    @CacheEvict(value = "banners", allEntries = true)
    public void updateBannerStatus(Long id, Integer status) {
        Banners banner = new Banners();
        banner.setId(id);
        banner.setStatus(status);
        banner.setUpdatedTime(LocalDateTime.now());
        updateById(banner);
    }

    @Override
    @CacheEvict(value = "banners", allEntries = true)
    public void updateBannerSort(Long id, Integer sort) {
        Banners banner = new Banners();
        banner.setId(id);
        banner.setSort(sort);
        banner.setUpdatedTime(LocalDateTime.now());
        updateById(banner);
    }
}
