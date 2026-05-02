package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movie.dto.CreateOrderRequest;
import com.movie.entity.*;
import com.movie.mapper.OrdersMapper;
import com.movie.service.*;
import com.movie.util.QrCodeUtil;
import com.movie.vo.OrderDetailVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrdersServiceImpl extends ServiceImpl<OrdersMapper, Orders> implements OrdersService {

    @Autowired
    private OrderItemsService orderItemsService;

    @Autowired
    private SchedulesService schedulesService;

    @Autowired
    private SeatsService seatsService;

    @Autowired
    private FilmsService filmsService;

    @Autowired
    private CinemasService cinemasService;

    @Autowired
    private HallsService hallsService;

    @Autowired
    private UsersService usersService;

    @Override
    public IPage<Orders> getOrdersList(Page<Orders> page, Long userId, Integer status) {
        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(userId != null, Orders::getUserId, userId)
                .eq(status != null, Orders::getStatus, status)
                .orderByDesc(Orders::getCreatedTime);
        return page(page, queryWrapper);
    }

    @Override
    public IPage<OrderDetailVO> getOrdersListWithDetail(Page<Orders> page, Long userId, Integer status) {
        IPage<Orders> ordersPage = getOrdersList(page, userId, status);
        
        IPage<OrderDetailVO> voPage = new Page<>(ordersPage.getCurrent(), ordersPage.getSize(), ordersPage.getTotal());
        List<OrderDetailVO> voList = ordersPage.getRecords().stream()
                .map(this::convertToDetailVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);
        
        return voPage;
    }

    @Override
    public IPage<OrderDetailVO> getOrdersListWithDetail(Page<Orders> page, String orderNo, String username, Integer status) {
        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(orderNo != null && !orderNo.isEmpty(), Orders::getOrderNo, orderNo)
                .eq(status != null, Orders::getStatus, status)
                .orderByDesc(Orders::getCreatedTime);
        
        if (username != null && !username.isEmpty()) {
            List<Users> users = usersService.getUserList(new Page<>(1, 1000), username, null, null).getList();
            if (users.isEmpty()) {
                IPage<OrderDetailVO> emptyPage = new Page<>(page.getCurrent(), page.getSize(), 0);
                emptyPage.setRecords(new ArrayList<>());
                return emptyPage;
            }
            List<Long> userIds = users.stream().map(Users::getId).collect(Collectors.toList());
            queryWrapper.in(Orders::getUserId, userIds);
        }
        
        IPage<Orders> ordersPage = page(page, queryWrapper);
        
        IPage<OrderDetailVO> voPage = new Page<>(ordersPage.getCurrent(), ordersPage.getSize(), ordersPage.getTotal());
        List<OrderDetailVO> voList = ordersPage.getRecords().stream()
                .map(this::convertToDetailVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);
        
        return voPage;
    }

    private OrderDetailVO convertToDetailVO(Orders order) {
        OrderDetailVO vo = new OrderDetailVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setUserId(order.getUserId());
        vo.setScheduleId(order.getScheduleId());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setPaymentAmount(order.getPaymentAmount());
        vo.setDiscountAmount(order.getDiscountAmount());
        vo.setStatus(order.getStatus());
        vo.setPaymentMethod(order.getPaymentMethod());
        vo.setPaymentTime(order.getPaymentTime());
        vo.setExpireTime(order.getExpireTime());
        vo.setTicketQrCode(order.getTicketQrCode());
        vo.setRefundable(order.getRefundable());
        vo.setCreatedTime(order.getCreatedTime());
        vo.setUpdatedTime(order.getUpdatedTime());

        Users user = usersService.getUserById(order.getUserId());
        if (user != null) {
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
            vo.setPhone(user.getPhone());
            vo.setAvatar(user.getAvatar());
        }

        Schedules schedule = schedulesService.getScheduleById(order.getScheduleId());
        if (schedule != null) {
            vo.setStartTime(schedule.getStartTime());
            vo.setEndTime(schedule.getEndTime());
            vo.setUnitPrice(schedule.getPrice());

            Films film = filmsService.getFilmById(schedule.getFilmId());
            if (film != null) {
                vo.setFilmTitle(film.getTitle());
                vo.setFilmType(film.getType());
                vo.setFilmDuration(film.getDuration());
                vo.setFilmRating(film.getRating());
                vo.setFilmDescription(film.getDescription());
                vo.setPosterUrl(film.getPosterUrl());
            }

            Cinemas cinema = cinemasService.getCinemaById(schedule.getCinemaId());
            if (cinema != null) {
                vo.setCinemaName(cinema.getName());
                vo.setCinemaAddress(cinema.getAddress());
                vo.setCinemaPhone(cinema.getPhone());
            }

            Halls hall = hallsService.getHallById(schedule.getHallId());
            if (hall != null) {
                vo.setHallName(hall.getName());
            }
        }

        List<OrderItems> items = orderItemsService.getItemsByOrderId(order.getId());
        if (items != null && !items.isEmpty()) {
            vo.setSeatCount(items.size());
            String seatsStr = items.stream()
                    .map(OrderItems::getSeatCode)
                    .collect(Collectors.joining(", "));
            vo.setSeats(seatsStr);
        }

        return vo;
    }

    @Override
    public Orders getOrderById(Long id) {
        return getById(id);
    }

    @Override
    public Orders getOrderByOrderNo(String orderNo) {
        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Orders::getOrderNo, orderNo);
        return getOne(queryWrapper);
    }

    @Override
    public List<Orders> getOrdersByUserId(Long userId) {
        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Orders::getUserId, userId)
                .orderByDesc(Orders::getCreatedTime);
        return list(queryWrapper);
    }

    @Override
    public OrderDetailVO getOrderDetailById(Long id) {
        Orders order = getById(id);
        if (order == null) {
            return null;
        }

        OrderDetailVO vo = new OrderDetailVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setUserId(order.getUserId());
        vo.setScheduleId(order.getScheduleId());
        vo.setTotalAmount(order.getTotalAmount());
        vo.setPaymentAmount(order.getPaymentAmount());
        vo.setDiscountAmount(order.getDiscountAmount());
        vo.setStatus(order.getStatus());
        vo.setPaymentMethod(order.getPaymentMethod());
        vo.setPaymentTime(order.getPaymentTime());
        vo.setExpireTime(order.getExpireTime());
        vo.setTicketQrCode(order.getTicketQrCode());
        vo.setRefundable(order.getRefundable());
        vo.setCreatedTime(order.getCreatedTime());
        vo.setUpdatedTime(order.getUpdatedTime());

        Users user = usersService.getUserById(order.getUserId());
        if (user != null) {
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
            vo.setPhone(user.getPhone());
            vo.setAvatar(user.getAvatar());
        }

        Schedules schedule = schedulesService.getScheduleById(order.getScheduleId());
        if (schedule != null) {
            vo.setStartTime(schedule.getStartTime());
            vo.setEndTime(schedule.getEndTime());
            vo.setUnitPrice(schedule.getPrice());

            Films film = filmsService.getFilmById(schedule.getFilmId());
            if (film != null) {
                vo.setFilmTitle(film.getTitle());
                vo.setFilmType(film.getType());
                vo.setFilmDuration(film.getDuration());
                vo.setFilmRating(film.getRating());
                vo.setFilmDescription(film.getDescription());
                vo.setPosterUrl(film.getPosterUrl());
            }

            Cinemas cinema = cinemasService.getCinemaById(schedule.getCinemaId());
            if (cinema != null) {
                vo.setCinemaName(cinema.getName());
                vo.setCinemaAddress(cinema.getAddress());
                vo.setCinemaPhone(cinema.getPhone());
            }

            Halls hall = hallsService.getHallById(schedule.getHallId());
            if (hall != null) {
                vo.setHallName(hall.getName());
            }
        }

        List<OrderItems> items = orderItemsService.getItemsByOrderId(id);
        if (items != null && !items.isEmpty()) {
            vo.setSeatCount(items.size());
            String seatsStr = items.stream()
                    .map(OrderItems::getSeatCode)
                    .collect(Collectors.joining(", "));
            vo.setSeats(seatsStr);
        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Orders createOrder(CreateOrderRequest request) {
        Schedules schedule = schedulesService.getScheduleById(request.getScheduleId());
        if (schedule == null) {
            throw new RuntimeException("排片不存在");
        }

        List<Seats> seats = seatsService.getSeatsByIds(request.getSeatIds());
        if (seats.size() != request.getSeatIds().size()) {
            throw new RuntimeException("部分座位不存在");
        }

        Map<Integer, BigDecimal> multipliers = SeatsServiceImpl.getSeatTypeMultipliers();
        BigDecimal basePrice = schedule.getPrice();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Seats seat : seats) {
            BigDecimal multiplier = multipliers.getOrDefault(seat.getType(), BigDecimal.ONE);
            BigDecimal seatPrice = basePrice.multiply(multiplier).setScale(2, BigDecimal.ROUND_HALF_UP);
            totalAmount = totalAmount.add(seatPrice);
        }

        if (!seatsService.lockSeatsWithOptimisticLock(request.getSeatIds(), request.getScheduleId())) {
            throw new RuntimeException("部分座位已被占用，请刷新后重试");
        }

        Orders order = new Orders();
        order.setOrderNo(generateOrderNo());
        if (request.getUserId() == null) {
            throw new RuntimeException("用户ID不能为空");
        }
        order.setUserId(request.getUserId());
        order.setScheduleId(request.getScheduleId());
        order.setTotalAmount(totalAmount);
        
        BigDecimal discountAmount = calculateDiscount(totalAmount);
        BigDecimal paymentAmount = totalAmount.subtract(discountAmount);
        
        if (request.getPaymentAmount() != null && request.getPaymentAmount().compareTo(BigDecimal.ZERO) > 0) {
            paymentAmount = request.getPaymentAmount();
        }
        
        order.setPaymentAmount(paymentAmount);
        order.setDiscountAmount(discountAmount);
        order.setStatus(0);
        order.setExpireTime(LocalDateTime.now().plusMinutes(15));
        order.setRefundable(1);
        order.setCreatedTime(LocalDateTime.now());
        order.setUpdatedTime(LocalDateTime.now());
        save(order);

        for (Seats seat : seats) {
            BigDecimal multiplier = multipliers.getOrDefault(seat.getType(), BigDecimal.ONE);
            BigDecimal seatPrice = basePrice.multiply(multiplier).setScale(2, BigDecimal.ROUND_HALF_UP);
            
            OrderItems item = new OrderItems();
            item.setOrderId(order.getId());
            item.setScheduleId(request.getScheduleId());
            item.setSeatId(seat.getId());
            item.setSeatCode(seat.getSeatCode());
            item.setPrice(seatPrice);
            item.setCreatedTime(LocalDateTime.now());
            orderItemsService.addItem(item);
        }

        schedule.setBookedSeats(schedule.getBookedSeats() + request.getSeatIds().size());
        schedule.setRemainingSeats(schedule.getRemainingSeats() - request.getSeatIds().size());
        schedulesService.updateSchedule(schedule);

        return order;
    }

    private BigDecimal calculateDiscount(BigDecimal totalAmount) {
        if (totalAmount.compareTo(new BigDecimal("200")) >= 0) {
            return totalAmount.multiply(new BigDecimal("0.15")).setScale(2, BigDecimal.ROUND_HALF_UP);
        }
        if (totalAmount.compareTo(new BigDecimal("100")) >= 0) {
            return totalAmount.multiply(new BigDecimal("0.10")).setScale(2, BigDecimal.ROUND_HALF_UP);
        }
        return BigDecimal.ZERO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String payOrder(String orderNo, String paymentMethod) {
        Orders order = getOrderByOrderNo(orderNo);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态异常");
        }

        if (order.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("订单已过期");
        }

        order.setStatus(1);
        order.setPaymentMethod(paymentMethod);
        order.setPaymentTime(LocalDateTime.now());
        order.setUpdatedTime(LocalDateTime.now());

        String qrCode = QrCodeUtil.generateTicketQrCode(orderNo);
        order.setTicketQrCode(qrCode);
        updateById(order);

        return qrCode;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(String orderNo) {
        Orders order = getOrderByOrderNo(orderNo);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getStatus() != 0) {
            throw new RuntimeException("只能取消待支付订单");
        }

        order.setStatus(3);
        order.setUpdatedTime(LocalDateTime.now());
        updateById(order);

        List<OrderItems> items = orderItemsService.getItemsByOrderId(order.getId());
        orderItemsService.deleteItemsByOrderId(order.getId());

        Schedules schedule = schedulesService.getScheduleById(order.getScheduleId());
        schedule.setBookedSeats(schedule.getBookedSeats() - items.size());
        schedule.setRemainingSeats(schedule.getRemainingSeats() + items.size());
        schedulesService.updateSchedule(schedule);
    }

    @Override
    public void updateOrderStatus(String orderNo, Integer status) {
        Orders order = new Orders();
        order.setOrderNo(orderNo);
        order.setStatus(status);
        order.setUpdatedTime(LocalDateTime.now());
        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Orders::getOrderNo, orderNo);
        update(order, queryWrapper);
    }

    @Override
    public String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
