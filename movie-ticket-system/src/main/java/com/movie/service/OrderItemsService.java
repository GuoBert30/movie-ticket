package com.movie.service;

import com.movie.entity.OrderItems;

import java.util.List;

public interface OrderItemsService {

    OrderItems getItemById(Long id);

    List<OrderItems> getItemsByOrderId(Long orderId);

    void addItem(OrderItems item);

    void deleteItem(Long id);

    void deleteItemsByOrderId(Long orderId);
}
