package com.movie.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.dto.ChangePasswordRequest;
import com.movie.dto.LoginRequest;
import com.movie.dto.LoginResponse;
import com.movie.dto.RegisterRequest;
import com.movie.dto.UpdateUserRequest;
import com.movie.entity.Users;
import com.movie.vo.PageResult;
import com.movie.vo.UserStatusStatsVO;

public interface UsersService {

    void register(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    void logout(String token);

    LoginResponse refreshToken(String token);

    Users getUserById(Long userId);

    Users getUserByUsername(String username);

    void updateUser(Long userId, UpdateUserRequest request);

    void changePassword(Long userId, ChangePasswordRequest request);

    PageResult<Users> getUserList(Page<Users> page, String username, String phone, Integer status);

    void updateUserStatus(Long userId, Integer status);

    void deleteUser(Long userId);

    UserStatusStatsVO getUserStatusStats();
}
