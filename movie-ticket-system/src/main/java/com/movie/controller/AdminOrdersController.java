package com.movie.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.entity.Orders;
import com.movie.service.OrdersService;
import com.movie.vo.OrderDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理后台-订单管理", description = "管理后台订单相关接口")
@RestController
@RequestMapping("/v1/admin/orders")
@Validated
public class AdminOrdersController {

    @Autowired
    private OrdersService ordersService;

    @GetMapping
    @Operation(summary = "订单列表查询", description = "查询所有订单列表，支持分页和条件筛选（管理员专用）")
    public Result<IPage<OrderDetailVO>> getOrdersList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "订单号") @RequestParam(required = false) String orderNo,
            @Parameter(description = "用户名") @RequestParam(required = false) String username,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Page<Orders> pageParam = new Page<>(page, size);
        IPage<OrderDetailVO> ordersList = ordersService.getOrdersListWithDetail(pageParam, orderNo, username, status);
        return Result.success(ordersList);
    }

    @GetMapping("/{id}")
    @Operation(summary = "订单详情查询", description = "根据ID查询订单详细信息")
    public Result<?> getOrderById(@Parameter(description = "订单ID") @PathVariable Long id) {
        OrderDetailVO orderDetail = ordersService.getOrderDetailById(id);
        if (orderDetail == null) {
            return Result.error("订单不存在");
        }
        return Result.success(orderDetail);
    }
}
