package com.ibardo.spring_shop.service.order;

import com.ibardo.spring_shop.dto.OrderDto;
import com.ibardo.spring_shop.model.Order;

import java.util.List;

public interface IOrderService {

    Order placeOrder(Long userId);
    OrderDto getOrder(Long orderId);

    List<OrderDto> getUserOrders(Long userId);

    OrderDto convertToDto(Order order);
}
