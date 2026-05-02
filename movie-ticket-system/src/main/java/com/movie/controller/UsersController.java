package com.movie.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.dto.ChangePasswordRequest;
import com.movie.dto.UpdateUserRequest;
import com.movie.entity.Users;
import com.movie.service.UsersService;
import com.movie.vo.PageResult;
import com.movie.vo.UserStatusStatsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "用户管理", description = "用户相关接口")
@RestController
@RequestMapping("/v1/users")
@Validated
public class UsersController {

    @Autowired
    private UsersService usersService;

    private Long getUserIdFromPrincipal(Map<String, Object> principal) {
        Object userIdObj = principal.get("userId");
        if (userIdObj instanceof Integer) {
            return ((Integer) userIdObj).longValue();
        } else if (userIdObj instanceof Long) {
            return (Long) userIdObj;
        }
        return null;
    }

    @GetMapping("/me")
    @Operation(summary = "获取当前用户信息", description = "根据JWT令牌获取当前登录用户的详细信息")
    public Result<Users> getCurrentUser() {
        Map<String, Object> principal = (Map<String, Object>) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String role = (String) principal.get("role");
        
        if ("ADMIN".equals(role)) {
            return Result.error("请使用用户账号登录");
        }
        
        Long userId = getUserIdFromPrincipal(principal);
        Users user = usersService.getUserById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(user);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取用户信息", description = "根据ID查询用户详细信息")
    public Result<Users> getUserById(@Parameter(description = "用户ID") @PathVariable Long id) {
        Users user = usersService.getUserById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(user);
    }

    @PutMapping("/me")
    @Operation(summary = "更新当前用户信息", description = "更新当前登录用户的信息")
    public Result<Void> updateCurrentUser(@Validated @RequestBody UpdateUserRequest request) {
        Map<String, Object> principal = (Map<String, Object>) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String role = (String) principal.get("role");
        
        if ("ADMIN".equals(role)) {
            return Result.error("请使用用户账号登录");
        }
        
        Long userId = getUserIdFromPrincipal(principal);
        Users user = usersService.getUserById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        usersService.updateUser(user.getId(), request);
        return Result.success("更新成功");
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新用户信息", description = "更新指定用户的信息")
    public Result<Void> updateUser(
            @Parameter(description = "用户ID") @PathVariable Long id,
            @Validated @RequestBody UpdateUserRequest request) {
        usersService.updateUser(id, request);
        return Result.success("更新成功");
    }

    @PutMapping("/password")
    @Operation(summary = "修改密码", description = "修改当前用户的密码")
    public Result<Void> changePassword(@Validated @RequestBody ChangePasswordRequest request) {
        Map<String, Object> principal = (Map<String, Object>) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String role = (String) principal.get("role");
        
        if ("ADMIN".equals(role)) {
            return Result.error("请使用用户账号登录");
        }
        
        Long userId = getUserIdFromPrincipal(principal);
        Users user = usersService.getUserById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        usersService.changePassword(user.getId(), request);
        return Result.success("密码修改成功");
    }

    @GetMapping("/admin/list")
    @Operation(summary = "管理员获取用户列表", description = "管理员分页查询用户列表，支持条件筛选")
    public Result<PageResult<Users>> getUserList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "用户名") @RequestParam(required = false) String username,
            @Parameter(description = "手机号") @RequestParam(required = false) String phone,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Page<Users> pageParam = new Page<>(page, size);
        PageResult<Users> userPage = usersService.getUserList(pageParam, username, phone, status);
        return Result.success(userPage);
    }

    @PutMapping("/admin/{id}/status")
    @Operation(summary = "管理员更新用户状态", description = "管理员启用/禁用用户账号")
    public Result<Void> updateUserStatus(
            @Parameter(description = "用户ID") @PathVariable Long id,
            @Parameter(description = "状态(0-禁用,1-启用)") @RequestParam Integer status) {
        usersService.updateUserStatus(id, status);
        return Result.success("状态更新成功");
    }

    @DeleteMapping("/admin/{id}")
    @Operation(summary = "管理员删除用户", description = "管理员删除指定用户")
    public Result<Void> deleteUser(@Parameter(description = "用户ID") @PathVariable Long id) {
        usersService.deleteUser(id);
        return Result.success("删除成功");
    }

    @GetMapping("/admin/stats")
    @Operation(summary = "管理员获取用户状态统计", description = "获取用户状态统计信息，包括正常用户数、禁用用户数、从未登录用户数等")
    public Result<UserStatusStatsVO> getUserStatusStats() {
        UserStatusStatsVO stats = usersService.getUserStatusStats();
        return Result.success(stats);
    }
}
