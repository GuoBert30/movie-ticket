package com.movie.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.entity.Administrators;

import java.util.List;

public interface AdministratorsService {

    IPage<Administrators> getAdminList(Page<Administrators> page, String username, Integer status);

    Administrators getAdminById(Long id);

    Administrators getAdminByUsername(String username);

    List<Administrators> getAllAdmins();

    void addAdmin(Administrators admin);

    void updateAdmin(Administrators admin);

    void deleteAdmin(Long id);

    void updateAdminStatus(Long id, Integer status);

    void updateLastLoginTime(Long id);
}
