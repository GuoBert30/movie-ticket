package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.entity.SystemConfigs;
import com.movie.mapper.SystemConfigsMapper;
import com.movie.service.SystemConfigsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class SystemConfigsServiceImpl extends ServiceImpl<SystemConfigsMapper, SystemConfigs> implements SystemConfigsService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_PREFIX = "system_config:";

    @Override
    public IPage<SystemConfigs> getConfigList(Page<SystemConfigs> page, String key, Integer status) {
        LambdaQueryWrapper<SystemConfigs> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(key), SystemConfigs::getKey, key)
                .eq(status != null, SystemConfigs::getStatus, status)
                .orderByDesc(SystemConfigs::getCreatedTime);
        return page(page, queryWrapper);
    }

    @Override
    public SystemConfigs getConfigById(Integer id) {
        return getById(id);
    }

    @Override
    public SystemConfigs getConfigByKey(String key) {
        String cacheKey = CACHE_PREFIX + key;
        Object cachedValue = redisTemplate.opsForValue().get(cacheKey);
        if (cachedValue != null) {
            SystemConfigs config = new SystemConfigs();
            config.setKey(key);
            config.setValue(cachedValue.toString());
            return config;
        }

        LambdaQueryWrapper<SystemConfigs> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SystemConfigs::getKey, key)
                .eq(SystemConfigs::getStatus, 1);
        SystemConfigs config = getOne(queryWrapper);

        if (config != null) {
            redisTemplate.opsForValue().set(cacheKey, config.getValue(), 1, TimeUnit.HOURS);
        }

        return config;
    }

    @Override
    public List<SystemConfigs> getAllConfigs() {
        LambdaQueryWrapper<SystemConfigs> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SystemConfigs::getStatus, 1)
                .orderByAsc(SystemConfigs::getKey);
        return list(queryWrapper);
    }

    @Override
    public void addConfig(SystemConfigs config) {
        config.setCreatedTime(LocalDateTime.now());
        config.setUpdatedTime(LocalDateTime.now());
        config.setStatus(1);
        save(config);

        String cacheKey = CACHE_PREFIX + config.getKey();
        redisTemplate.opsForValue().set(cacheKey, config.getValue(), 1, TimeUnit.HOURS);
    }

    @Override
    public void updateConfig(SystemConfigs config) {
        config.setUpdatedTime(LocalDateTime.now());
        updateById(config);

        String cacheKey = CACHE_PREFIX + config.getKey();
        redisTemplate.delete(cacheKey);
        redisTemplate.opsForValue().set(cacheKey, config.getValue(), 1, TimeUnit.HOURS);
    }

    @Override
    public void deleteConfig(Integer id) {
        SystemConfigs config = getById(id);
        if (config != null) {
            removeById(id);

            String cacheKey = CACHE_PREFIX + config.getKey();
            redisTemplate.delete(cacheKey);
        }
    }

    @Override
    public void updateConfigStatus(Integer id, Integer status) {
        SystemConfigs config = new SystemConfigs();
        config.setId(id);
        config.setStatus(status);
        config.setUpdatedTime(LocalDateTime.now());
        updateById(config);

        SystemConfigs originalConfig = getById(id);
        if (originalConfig != null) {
            String cacheKey = CACHE_PREFIX + originalConfig.getKey();
            if (status == 0) {
                redisTemplate.delete(cacheKey);
            } else {
                redisTemplate.opsForValue().set(cacheKey, originalConfig.getValue(), 1, TimeUnit.HOURS);
            }
        }
    }

    @Override
    public String getConfigValue(String key) {
        SystemConfigs config = getConfigByKey(key);
        return config != null ? config.getValue() : null;
    }

    @Override
    public void updateConfigValue(String key, String value) {
        LambdaQueryWrapper<SystemConfigs> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SystemConfigs::getKey, key);
        SystemConfigs config = getOne(queryWrapper);

        if (config != null) {
            config.setValue(value);
            config.setUpdatedTime(LocalDateTime.now());
            updateById(config);

            String cacheKey = CACHE_PREFIX + key;
            redisTemplate.delete(cacheKey);
            redisTemplate.opsForValue().set(cacheKey, value, 1, TimeUnit.HOURS);
        }
    }
}
