package com.movie;

import com.movie.dto.CreateOrderRequest;
import com.movie.dto.LoginRequest;
import com.movie.dto.LoginResponse;
import com.movie.dto.RegisterRequest;
import com.movie.entity.Orders;
import com.movie.service.OrdersService;
import com.movie.service.UsersService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class EdgeCaseTest {

    @Autowired
    private UsersService usersService;

    @Autowired
    private OrdersService ordersService;

    @Test
    public void testEmptyUsername() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("");
        request.setPassword("password123");
        request.setNickname("测试用户");

        assertThrows(RuntimeException.class, () -> usersService.register(request));
    }

    @Test
    public void testShortPassword() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("testuser");
        request.setPassword("123");
        request.setNickname("测试用户");

        assertThrows(RuntimeException.class, () -> usersService.register(request));
    }

    @Test
    public void testDuplicateUsername() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("testuser");
        request.setPassword("password123");
        request.setNickname("测试用户");

        usersService.register(request);
        assertThrows(RuntimeException.class, () -> usersService.register(request));
    }

    @Test
    public void testEmptyOrder() {
        CreateOrderRequest orderRequest = new CreateOrderRequest();
        orderRequest.setScheduleId(null);
        orderRequest.setSeatIds(null);

        assertThrows(RuntimeException.class, () -> ordersService.createOrder(orderRequest));
    }

    @Test
    public void testInvalidScheduleId() {
        CreateOrderRequest orderRequest = new CreateOrderRequest();
        orderRequest.setScheduleId(999999L);
        orderRequest.setSeatIds(java.util.Arrays.asList(1L, 2L));

        assertThrows(RuntimeException.class, () -> ordersService.createOrder(orderRequest));
    }

    @Test
    public void testEmptySeatIds() {
        CreateOrderRequest orderRequest = new CreateOrderRequest();
        orderRequest.setScheduleId(1L);
        orderRequest.setSeatIds(java.util.Collections.emptyList());

        assertThrows(RuntimeException.class, () -> ordersService.createOrder(orderRequest));
    }

    @Test
    public void testWrongPassword() {
        LoginRequest request = new LoginRequest();
        request.setUsername("testuser");
        request.setPassword("wrongpassword");

        assertThrows(RuntimeException.class, () -> usersService.login(request));
    }

    @Test
    public void testNonExistentUser() {
        LoginRequest request = new LoginRequest();
        request.setUsername("nonexistent");
        request.setPassword("password123");

        assertThrows(RuntimeException.class, () -> usersService.login(request));
    }
}
