package com.movie.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.dto.CreateRefundRequest;
import com.movie.entity.RefundApplications;
import com.movie.service.RefundApplicationsService;
import com.movie.vo.RefundVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "退票管理", description = "退票相关接口")
@RestController
@RequestMapping("/v1/refunds")
@Validated
public class RefundApplicationsController {

    @Autowired
    private RefundApplicationsService refundApplicationsService;

    @GetMapping
    @Operation(summary = "退票申请列表查询", description = "查询退票申请列表，支持分页和条件筛选")
    public Result<IPage<RefundVO>> getRefundList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "用户名") @RequestParam(required = false) String username,
            @Parameter(description = "订单号") @RequestParam(required = false) String orderNo,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Page<RefundVO> pageParam = new Page<>(page, size);
        IPage<RefundVO> refundList = refundApplicationsService.getRefundList(pageParam, username, orderNo, status);
        return Result.success(refundList);
    }

    @GetMapping("/{id}")
    @Operation(summary = "退票申请详情查询", description = "根据ID查询退票申请详细信息")
    public Result<RefundVO> getRefundById(@Parameter(description = "退票申请ID") @PathVariable Long id) {
        RefundVO refund = refundApplicationsService.getRefundById(id);
        if (refund == null) {
            return Result.error("退票申请不存在");
        }
        return Result.success(refund);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "根据用户ID查询退票申请列表", description = "查询指定用户的所有退票申请")
    public Result<List<RefundVO>> getRefundsByUserId(@Parameter(description = "用户ID") @PathVariable Long userId) {
        List<RefundVO> refundList = refundApplicationsService.getRefundsByUserId(userId);
        return Result.success(refundList);
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "根据订单ID查询退票申请列表", description = "查询指定订单的退票申请")
    public Result<List<RefundVO>> getRefundsByOrderId(@Parameter(description = "订单ID") @PathVariable Long orderId) {
        List<RefundVO> refundList = refundApplicationsService.getRefundsByOrderId(orderId);
        return Result.success(refundList);
    }

    @PostMapping
    @Operation(summary = "创建退票申请", description = "提交新的退票申请")
    public Result<RefundApplications> createRefund(@Validated @RequestBody CreateRefundRequest request) {
        RefundApplications refund = refundApplicationsService.createRefund(request);
        return Result.success(refund);
    }

    @PutMapping("/{id}/process")
    @Operation(summary = "处理退票申请", description = "管理员处理退票申请")
    public Result<Void> processRefund(
            @Parameter(description = "退票申请ID") @PathVariable Long id,
            @Parameter(description = "状态") @RequestParam Integer status,
            @Parameter(description = "处理人ID") @RequestParam Long processorId,
            @Parameter(description = "备注") @RequestParam(required = false) String remark) {
        refundApplicationsService.processRefund(id, status, processorId, remark);
        return Result.success("处理成功");
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新退票申请状态", description = "更新退票申请的状态")
    public Result<Void> updateRefundStatus(
            @Parameter(description = "退票申请ID") @PathVariable Long id,
            @Parameter(description = "状态") @RequestParam Integer status) {
        refundApplicationsService.updateRefundStatus(id, status);
        return Result.success("状态更新成功");
    }
}
