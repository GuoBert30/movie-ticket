package com.movie.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.dto.CreateOrderRequest;
import com.movie.entity.Orders;
import com.movie.service.OrdersService;
import com.movie.vo.OrderDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "订单管理", description = "订单相关接口")
@RestController
@RequestMapping("/v1/orders")
@Validated
public class OrdersController {

    @Autowired
    private OrdersService ordersService;

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Map) {
            Map<?, ?> principal = (Map<?, ?>) authentication.getPrincipal();
            Object userId = principal.get("userId");
            if (userId instanceof Long) {
                return (Long) userId;
            } else if (userId instanceof Integer) {
                return ((Integer) userId).longValue();
            }
        }
        return null;
    }

    @GetMapping
    @Operation(summary = "订单列表查询", description = "查询当前用户的订单列表，支持分页和条件筛选")
    public Result<IPage<OrderDetailVO>> getOrdersList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error("用户未登录");
        }
        Page<Orders> pageParam = new Page<>(page, size);
        IPage<OrderDetailVO> ordersList = ordersService.getOrdersListWithDetail(pageParam, userId, status);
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

    @GetMapping("/orderNo/{orderNo}")
    @Operation(summary = "根据订单号查询订单", description = "根据订单号查询订单详情")
    public Result<Orders> getOrderByOrderNo(@Parameter(description = "订单号") @PathVariable String orderNo) {
        Orders order = ordersService.getOrderByOrderNo(orderNo);
        if (order == null) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "根据用户ID查询订单列表", description = "查询指定用户的所有订单")
    public Result<List<Orders>> getOrdersByUserId(@Parameter(description = "用户ID") @PathVariable Long userId) {
        List<Orders> ordersList = ordersService.getOrdersByUserId(userId);
        return Result.success(ordersList);
    }

    @PostMapping
    @Operation(summary = "创建订单", description = "创建新订单")
    public Result<Orders> createOrder(@Validated @RequestBody CreateOrderRequest request) {
        Long userId = getCurrentUserId();
        if (userId == null) {
            return Result.error("用户未登录");
        }
        request.setUserId(userId);
        Orders order = ordersService.createOrder(request);
        return Result.success(order);
    }

    @PostMapping("/{orderNo}/pay")
    @Operation(summary = "支付订单", description = "支付指定订单")
    public Result<Map<String, Object>> payOrder(
            @Parameter(description = "订单号") @PathVariable String orderNo,
            @Parameter(description = "支付方式") @RequestParam String paymentMethod) {
        String ticketQrCode = ordersService.payOrder(orderNo, paymentMethod);
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("success", true);
        result.put("ticketQrCode", ticketQrCode);
        return Result.success(result);
    }

    @PostMapping("/{orderNo}/cancel")
    @Operation(summary = "取消订单", description = "取消指定订单")
    public Result<Void> cancelOrder(@Parameter(description = "订单号") @PathVariable String orderNo) {
        ordersService.cancelOrder(orderNo);
        return Result.success("订单已取消");
    }

    @PutMapping("/{orderNo}/status")
    @Operation(summary = "更新订单状态", description = "更新订单的状态")
    public Result<Void> updateOrderStatus(
            @Parameter(description = "订单号") @PathVariable String orderNo,
            @Parameter(description = "状态") @RequestParam Integer status) {
        ordersService.updateOrderStatus(orderNo, status);
        return Result.success("状态更新成功");
    }
}
