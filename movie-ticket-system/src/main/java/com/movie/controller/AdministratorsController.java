package com.movie.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.dto.AdminLoginRequest;
import com.movie.entity.Administrators;
import com.movie.service.AdministratorsService;
import com.movie.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "管理员管理", description = "管理员相关接口")
@RestController
@RequestMapping("/v1/admin/administrators")
@Validated
public class AdministratorsController {

    @Autowired
    private AdministratorsService administratorsService;

    @Autowired
    private JwtUtil jwtUtil;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PostMapping("/login")
    @Operation(summary = "管理员登录", description = "管理员登录验证")
    public Result<Map<String, Object>> login(@Validated @RequestBody AdminLoginRequest request) {
        Administrators admin = administratorsService.getAdminByUsername(request.getUsername());
        if (admin == null) {
            return Result.error("用户名或密码错误");
        }

        if (!passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            return Result.error("用户名或密码错误");
        }

        if (admin.getStatus() != 1) {
            return Result.error("账号已被禁用");
        }

        administratorsService.updateLastLoginTime(admin.getId());

        String token = jwtUtil.generateToken(admin.getId(), admin.getUsername(), "ADMIN");
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("admin", admin);
        return Result.success(data);
    }

    @GetMapping
    @Operation(summary = "管理员列表查询", description = "查询管理员列表，支持分页和条件筛选")
    public Result<IPage<Administrators>> getAdminList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "用户名") @RequestParam(required = false) String username,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Page<Administrators> pageParam = new Page<>(page, size);
        IPage<Administrators> adminList = administratorsService.getAdminList(pageParam, username, status);
        return Result.success(adminList);
    }

    @GetMapping("/{id}")
    @Operation(summary = "管理员详情查询", description = "根据ID查询管理员详细信息")
    public Result<Administrators> getAdminById(@Parameter(description = "管理员ID") @PathVariable Long id) {
        Administrators admin = administratorsService.getAdminById(id);
        if (admin == null) {
            return Result.error("管理员不存在");
        }
        return Result.success(admin);
    }

    @GetMapping("/all")
    @Operation(summary = "获取所有管理员", description = "获取所有管理员列表")
    public Result<List<Administrators>> getAllAdmins() {
        List<Administrators> adminList = administratorsService.getAllAdmins();
        return Result.success(adminList);
    }

    @PostMapping
    @Operation(summary = "添加管理员", description = "添加新管理员")
    public Result<Void> addAdmin(@Validated @RequestBody Administrators admin) {
        administratorsService.addAdmin(admin);
        return Result.success("添加成功");
    }

    @PutMapping
    @Operation(summary = "修改管理员", description = "修改管理员信息")
    public Result<Void> updateAdmin(@Validated @RequestBody Administrators admin) {
        administratorsService.updateAdmin(admin);
        return Result.success("修改成功");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除管理员", description = "删除指定管理员")
    public Result<Void> deleteAdmin(@Parameter(description = "管理员ID") @PathVariable Long id) {
        administratorsService.deleteAdmin(id);
        return Result.success("删除成功");
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新管理员状态", description = "更新管理员的启用/禁用状态")
    public Result<Void> updateAdminStatus(
            @Parameter(description = "管理员ID") @PathVariable Long id,
            @Parameter(description = "状态") @RequestParam Integer status) {
        administratorsService.updateAdminStatus(id, status);
        return Result.success("状态更新成功");
    }
}
