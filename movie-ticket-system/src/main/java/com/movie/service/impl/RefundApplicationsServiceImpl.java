package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.dto.CreateRefundRequest;
import com.movie.entity.Orders;
import com.movie.entity.OrderItems;
import com.movie.entity.RefundApplications;
import com.movie.entity.Schedules;
import com.movie.mapper.OrdersMapper;
import com.movie.mapper.RefundApplicationsMapper;
import com.movie.service.*;
import com.movie.vo.RefundVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class RefundApplicationsServiceImpl extends ServiceImpl<RefundApplicationsMapper, RefundApplications> implements RefundApplicationsService {

    @Autowired
    private RefundApplicationsMapper refundApplicationsMapper;

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private OrderItemsService orderItemsService;

    @Autowired
    private SeatsService seatsService;

    @Autowired
    private SchedulesService schedulesService;

    @Override
    public IPage<RefundVO> getRefundList(Page<RefundVO> page, String username, String orderNo, Integer status) {
        return refundApplicationsMapper.selectRefundVOPage(page, username, orderNo, status);
    }

    @Override
    public RefundVO getRefundById(Long id) {
        return refundApplicationsMapper.selectRefundVOById(id);
    }

    @Override
    public List<RefundVO> getRefundsByUserId(Long userId) {
        return refundApplicationsMapper.selectRefundVOByUserId(userId);
    }

    @Override
    public List<RefundVO> getRefundsByOrderId(Long orderId) {
        return refundApplicationsMapper.selectRefundVOByOrderId(orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RefundApplications createRefund(CreateRefundRequest request) {
        Orders order = ordersMapper.selectById(request.getOrderId());
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getStatus() != 1) {
            throw new RuntimeException("只能对已支付的订单申请退票");
        }

        if (order.getRefundable() != 1) {
            throw new RuntimeException("该订单不支持退票");
        }

        LambdaQueryWrapper<RefundApplications> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RefundApplications::getOrderId, request.getOrderId());
        RefundApplications existingRefund = getOne(queryWrapper);
        if (existingRefund != null) {
            if (existingRefund.getStatus() == 0) {
                throw new RuntimeException("该订单已在退款中，请耐心等待处理");
            } else if (existingRefund.getStatus() == 1) {
                throw new RuntimeException("该订单已退款成功");
            } else {
                existingRefund.setStatus(0);
                existingRefund.setReason(request.getReason());
                existingRefund.setUpdatedTime(LocalDateTime.now());
                updateById(existingRefund);
                
                order.setStatus(5);
                order.setUpdatedTime(LocalDateTime.now());
                ordersMapper.updateById(order);
                
                return existingRefund;
            }
        }

        order.setStatus(5);
        order.setUpdatedTime(LocalDateTime.now());
        ordersMapper.updateById(order);

        RefundApplications refund = new RefundApplications();
        refund.setOrderId(request.getOrderId());
        refund.setUserId(request.getUserId());
        refund.setReason(request.getReason());
        refund.setStatus(0);
        refund.setRefundAmount(order.getPaymentAmount());
        refund.setCreatedTime(LocalDateTime.now());
        refund.setUpdatedTime(LocalDateTime.now());
        save(refund);

        return refund;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processRefund(Long id, Integer status, Long processorId, String remark) {
        RefundApplications refund = getById(id);
        if (refund == null) {
            throw new RuntimeException("退票申请不存在");
        }

        if (refund.getStatus() != 0) {
            throw new RuntimeException("该退票申请已处理");
        }

        refund.setStatus(status);
        refund.setProcessedTime(LocalDateTime.now());
        refund.setProcessorId(processorId);
        refund.setUpdatedTime(LocalDateTime.now());
        updateById(refund);

        Orders order = ordersMapper.selectById(refund.getOrderId());
        
        if (status == 1) {
            order.setStatus(3);
            order.setUpdatedTime(LocalDateTime.now());
            ordersMapper.updateById(order);

            List<OrderItems> items = orderItemsService.getItemsByOrderId(refund.getOrderId());
            for (OrderItems item : items) {
                seatsService.updateSeatStatus(item.getSeatId(), 1);
            }

            Schedules schedule = schedulesService.getScheduleById(order.getScheduleId());
            schedule.setBookedSeats(schedule.getBookedSeats() - items.size());
            schedule.setRemainingSeats(schedule.getRemainingSeats() + items.size());
            schedulesService.updateSchedule(schedule);
        } else if (status == 2) {
            order.setStatus(1);
            order.setUpdatedTime(LocalDateTime.now());
            ordersMapper.updateById(order);
        }
    }

    @Override
    public void updateRefundStatus(Long id, Integer status) {
        RefundApplications refund = new RefundApplications();
        refund.setId(id);
        refund.setStatus(status);
        refund.setUpdatedTime(LocalDateTime.now());
        updateById(refund);
    }
}
