package com.movie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.movie.entity.Banners;

import java.util.List;

public interface BannersService extends IService<Banners> {

    List<Banners> getActiveBanners();

    List<Banners> getAllBanners();

    Banners getBannerById(Long id);

    void addBanner(Banners banner);

    void updateBanner(Banners banner);

    void deleteBanner(Long id);

    void updateBannerStatus(Long id, Integer status);

    void updateBannerSort(Long id, Integer sort);
}
