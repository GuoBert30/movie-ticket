package com.movie.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.dto.CreateOrderRequest;
import com.movie.entity.Orders;
import com.movie.vo.OrderDetailVO;

import java.util.List;

public interface OrdersService {

    IPage<Orders> getOrdersList(Page<Orders> page, Long userId, Integer status);

    IPage<OrderDetailVO> getOrdersListWithDetail(Page<Orders> page, Long userId, Integer status);

    IPage<OrderDetailVO> getOrdersListWithDetail(Page<Orders> page, String orderNo, String username, Integer status);

    Orders getOrderById(Long id);

    Orders getOrderByOrderNo(String orderNo);

    List<Orders> getOrdersByUserId(Long userId);

    OrderDetailVO getOrderDetailById(Long id);

    Orders createOrder(CreateOrderRequest request);

    String payOrder(String orderNo, String paymentMethod);

    void cancelOrder(String orderNo);

    void updateOrderStatus(String orderNo, Integer status);

    String generateOrderNo();
}
