package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.entity.Administrators;
import com.movie.mapper.AdministratorsMapper;
import com.movie.service.AdministratorsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdministratorsServiceImpl extends ServiceImpl<AdministratorsMapper, Administrators> implements AdministratorsService {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public IPage<Administrators> getAdminList(Page<Administrators> page, String username, Integer status) {
        LambdaQueryWrapper<Administrators> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(username), Administrators::getUsername, username)
                .eq(status != null, Administrators::getStatus, status)
                .orderByDesc(Administrators::getCreatedTime);
        return page(page, queryWrapper);
    }

    @Override
    public Administrators getAdminById(Long id) {
        return getById(id);
    }

    @Override
    public Administrators getAdminByUsername(String username) {
        LambdaQueryWrapper<Administrators> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Administrators::getUsername, username);
        return getOne(queryWrapper);
    }

    @Override
    public List<Administrators> getAllAdmins() {
        LambdaQueryWrapper<Administrators> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Administrators::getStatus, 1)
                .orderByAsc(Administrators::getUsername);
        return list(queryWrapper);
    }

    @Override
    public void addAdmin(Administrators admin) {
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        admin.setCreatedTime(LocalDateTime.now());
        admin.setUpdatedTime(LocalDateTime.now());
        admin.setStatus(1);
        save(admin);
    }

    @Override
    public void updateAdmin(Administrators admin) {
        if (StringUtils.hasText(admin.getPassword())) {
            admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        }
        admin.setUpdatedTime(LocalDateTime.now());
        updateById(admin);
    }

    @Override
    public void deleteAdmin(Long id) {
        removeById(id);
    }

    @Override
    public void updateAdminStatus(Long id, Integer status) {
        Administrators admin = new Administrators();
        admin.setId(id);
        admin.setStatus(status);
        admin.setUpdatedTime(LocalDateTime.now());
        updateById(admin);
    }

    @Override
    public void updateLastLoginTime(Long id) {
        Administrators admin = new Administrators();
        admin.setId(id);
        admin.setLastLoginTime(LocalDateTime.now());
        updateById(admin);
    }
}
