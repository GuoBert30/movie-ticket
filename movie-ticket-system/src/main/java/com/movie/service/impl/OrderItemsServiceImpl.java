package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.entity.OrderItems;
import com.movie.mapper.OrderItemsMapper;
import com.movie.service.OrderItemsService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderItemsServiceImpl extends ServiceImpl<OrderItemsMapper, OrderItems> implements OrderItemsService {

    @Override
    public OrderItems getItemById(Long id) {
        return getById(id);
    }

    @Override
    public List<OrderItems> getItemsByOrderId(Long orderId) {
        LambdaQueryWrapper<OrderItems> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OrderItems::getOrderId, orderId);
        return list(queryWrapper);
    }

    @Override
    public void addItem(OrderItems item) {
        save(item);
    }

    @Override
    public void deleteItem(Long id) {
        removeById(id);
    }

    @Override
    public void deleteItemsByOrderId(Long orderId) {
        LambdaQueryWrapper<OrderItems> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OrderItems::getOrderId, orderId);
        remove(queryWrapper);
    }
}
