package com.example.order_management.service;

import com.example.order_management.dto.OrderRequestDto;
import com.example.order_management.dto.OrderResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface OrderService {
    OrderResponseDto createOrder(OrderRequestDto requestDto);

    List<OrderResponseDto> getAllOrders(int page, int size);
}
