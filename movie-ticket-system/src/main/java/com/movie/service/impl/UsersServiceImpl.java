package com.movie.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.dto.ChangePasswordRequest;
import com.movie.dto.LoginRequest;
import com.movie.dto.LoginResponse;
import com.movie.dto.RegisterRequest;
import com.movie.dto.UpdateUserRequest;
import com.movie.entity.Users;
import com.movie.exception.BusinessException;
import com.movie.mapper.UsersMapper;
import com.movie.service.UsersService;
import com.movie.util.JwtUtil;
import com.movie.vo.PageResult;
import com.movie.vo.UserStatusStatsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsersServiceImpl implements UsersService {

    @Autowired
    private UsersMapper usersMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public void register(RegisterRequest request) {
        LambdaQueryWrapper<Users> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Users::getUsername, request.getUsername())
                .or()
                .eq(Users::getPhone, request.getPhone())
                .or()
                .eq(Users::getEmail, request.getEmail());

        Users existUser = usersMapper.selectOne(queryWrapper);
        if (existUser != null) {
            throw new BusinessException("用户名/手机号/邮箱已存在");
        }

        Users user = new Users();
        user.setUsername(request.getUsername());
        user.setPassword(BCrypt.hashpw(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setNickname(request.getNickname());
        user.setGender(0);
        user.setStatus(1);
        user.setCreatedTime(LocalDateTime.now());
        user.setUpdatedTime(LocalDateTime.now());

        usersMapper.insert(user);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        LambdaQueryWrapper<Users> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Users::getUsername, request.getUsername());

        Users user = usersMapper.selectOne(queryWrapper);
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        if (!BCrypt.checkpw(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }

        user.setLastLoginTime(LocalDateTime.now());
        usersMapper.updateById(user);

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        return new LoginResponse(user.getId(), user.getUsername(), user.getNickname(), user.getAvatar(), token, jwtUtil.getExpirationDateFromToken(token).getTime());
    }

    @Override
    public void logout(String token) {
    }

    @Override
    public LoginResponse refreshToken(String token) {
        String username = jwtUtil.getUsernameFromToken(token);
        if (username == null) {
            throw new BusinessException("token无效");
        }

        LambdaQueryWrapper<Users> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Users::getUsername, username);
        Users user = usersMapper.selectOne(queryWrapper);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        String newToken = jwtUtil.generateToken(user.getId(), user.getUsername());
        return new LoginResponse(user.getId(), user.getUsername(), user.getNickname(), user.getAvatar(), newToken, jwtUtil.getExpirationDateFromToken(newToken).getTime());
    }

    @Override
    public Users getUserById(Long userId) {
        return usersMapper.selectById(userId);
    }

    @Override
    public Users getUserByUsername(String username) {
        LambdaQueryWrapper<Users> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Users::getUsername, username);
        return usersMapper.selectOne(queryWrapper);
    }

    @Override
    public void updateUser(Long userId, UpdateUserRequest request) {
        Users user = usersMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        if (request.getPhone() != null && !request.getPhone().isEmpty()) {
            user.setPhone(request.getPhone());
        }
        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            user.setEmail(request.getEmail());
        }
        if (request.getGender() != null) {
            user.setGender(request.getGender());
        }
        if (request.getBirthDate() != null && !request.getBirthDate().isEmpty()) {
            user.setBirthDate(LocalDate.parse(request.getBirthDate()));
        }

        user.setUpdatedTime(LocalDateTime.now());
        usersMapper.updateById(user);
    }

    @Override
    public void changePassword(Long userId, ChangePasswordRequest request) {
        Users user = usersMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (!BCrypt.checkpw(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("旧密码错误");
        }

        user.setPassword(BCrypt.hashpw(request.getNewPassword()));
        user.setUpdatedTime(LocalDateTime.now());
        usersMapper.updateById(user);
    }

    @Override
    public PageResult<Users> getUserList(Page<Users> page, String username, String phone, Integer status) {
        LambdaQueryWrapper<Users> queryWrapper = new LambdaQueryWrapper<>();
        
        if (username != null && !username.isEmpty()) {
            queryWrapper.like(Users::getUsername, username);
        }
        if (phone != null && !phone.isEmpty()) {
            queryWrapper.like(Users::getPhone, phone);
        }
        if (status != null) {
            queryWrapper.eq(Users::getStatus, status);
        }
        
        queryWrapper.orderByDesc(Users::getCreatedTime);
        
        Page<Users> result = usersMapper.selectPage(page, queryWrapper);
        
        List<Users> users = result.getRecords();
        users.forEach(user -> user.setPassword(null));
        
        return PageResult.of(result.getTotal(), (int) result.getPages(), users);
    }

    @Override
    public void updateUserStatus(Long userId, Integer status) {
        Users user = usersMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        user.setStatus(status);
        user.setUpdatedTime(LocalDateTime.now());
        usersMapper.updateById(user);
    }

    @Override
    public void deleteUser(Long userId) {
        Users user = usersMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        usersMapper.deleteById(userId);
    }

    @Override
    public UserStatusStatsVO getUserStatusStats() {
        UserStatusStatsVO stats = new UserStatusStatsVO();
        
        LambdaQueryWrapper<Users> totalWrapper = new LambdaQueryWrapper<>();
        stats.setTotalCount(usersMapper.selectCount(totalWrapper));
        
        LambdaQueryWrapper<Users> normalWrapper = new LambdaQueryWrapper<>();
        normalWrapper.eq(Users::getStatus, 1);
        stats.setNormalCount(usersMapper.selectCount(normalWrapper));
        
        LambdaQueryWrapper<Users> disabledWrapper = new LambdaQueryWrapper<>();
        disabledWrapper.eq(Users::getStatus, 0);
        stats.setDisabledCount(usersMapper.selectCount(disabledWrapper));
        
        LambdaQueryWrapper<Users> neverLoginWrapper = new LambdaQueryWrapper<>();
        neverLoginWrapper.isNull(Users::getLastLoginTime);
        stats.setNeverLoginCount(usersMapper.selectCount(neverLoginWrapper));
        
        return stats;
    }
}
