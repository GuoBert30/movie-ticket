package com.movie.controller;

import com.movie.common.Result;
import com.movie.dto.LoginRequest;
import com.movie.dto.LoginResponse;
import com.movie.dto.RegisterRequest;
import com.movie.service.UsersService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Tag(name = "用户认证", description = "用户认证相关接口")
@RestController
@RequestMapping("/v1/auth")
@Validated
public class AuthController {

    @Autowired
    private UsersService usersService;

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "新用户注册")
    public Result<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        usersService.register(request);
        return Result.success("注册成功");
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户登录验证")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = usersService.login(request);
        return Result.success(response);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "用户登出系统")
    public Result<Void> logout(@Parameter(description = "JWT令牌") @RequestHeader("Authorization") String token) {
        usersService.logout(token);
        return Result.success("登出成功");
    }

    @PostMapping("/refresh")
    @Operation(summary = "刷新令牌", description = "刷新JWT令牌")
    public Result<LoginResponse> refresh(@Parameter(description = "JWT令牌") @RequestHeader("Authorization") String token) {
        LoginResponse response = usersService.refreshToken(token);
        return Result.success(response);
    }
}
