package com.movie;

import com.movie.dto.CreateOrderRequest;
import com.movie.dto.LoginRequest;
import com.movie.dto.LoginResponse;
import com.movie.entity.Orders;
import com.movie.service.OrdersService;
import com.movie.service.UsersService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class BookingFlowTest {

    @Autowired
    private UsersService usersService;

    @Autowired
    private OrdersService ordersService;

    @Test
    public void testCompleteBookingFlow() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        LoginResponse loginResponse = usersService.login(loginRequest);
        assertNotNull(loginResponse);
        assertNotNull(loginResponse.getToken());

        CreateOrderRequest orderRequest = new CreateOrderRequest();
        orderRequest.setScheduleId(1L);
        orderRequest.setSeatIds(java.util.Arrays.asList(1L, 2L));

        Orders order = ordersService.createOrder(orderRequest);
        assertNotNull(order);
        assertNotNull(order.getOrderNo());
        assertEquals("PENDING", order.getStatus());
    }

    @Test
    public void testPaymentFlow() {
        CreateOrderRequest orderRequest = new CreateOrderRequest();
        orderRequest.setScheduleId(1L);
        orderRequest.setSeatIds(java.util.Arrays.asList(1L, 2L));

        Orders order = ordersService.createOrder(orderRequest);
        assertNotNull(order);

        ordersService.payOrder(order.getOrderNo(), "WECHAT_PAY");
        Orders paidOrder = ordersService.getOrderByOrderNo(order.getOrderNo());
        assertEquals("PAID", paidOrder.getStatus());
    }

    @Test
    public void testRefundFlow() {
        CreateOrderRequest orderRequest = new CreateOrderRequest();
        orderRequest.setScheduleId(1L);
        orderRequest.setSeatIds(java.util.Arrays.asList(1L, 2L));

        Orders order = ordersService.createOrder(orderRequest);
        assertNotNull(order);

        ordersService.payOrder(order.getOrderNo(), "WECHAT_PAY");
        ordersService.cancelOrder(order.getOrderNo());

        Orders cancelledOrder = ordersService.getOrderByOrderNo(order.getOrderNo());
        assertEquals("CANCELLED", cancelledOrder.getStatus());
    }
}
