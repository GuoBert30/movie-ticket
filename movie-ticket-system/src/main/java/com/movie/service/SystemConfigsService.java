package com.movie.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.entity.SystemConfigs;

import java.util.List;

public interface SystemConfigsService {

    IPage<SystemConfigs> getConfigList(Page<SystemConfigs> page, String key, Integer status);

    SystemConfigs getConfigById(Integer id);

    SystemConfigs getConfigByKey(String key);

    List<SystemConfigs> getAllConfigs();

    void addConfig(SystemConfigs config);

    void updateConfig(SystemConfigs config);

    void deleteConfig(Integer id);

    void updateConfigStatus(Integer id, Integer status);

    String getConfigValue(String key);

    void updateConfigValue(String key, String value);
}
