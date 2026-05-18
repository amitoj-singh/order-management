package com.example.order_management.service;

import com.example.order_management.dto.OrderRequestDto;
import com.example.order_management.dto.OrderResponseDto;
import com.example.order_management.entity.Order;
import com.example.order_management.exception.DuplicateOrderException;
import com.example.order_management.repository.OrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    public OrderServiceImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public OrderResponseDto createOrder(OrderRequestDto requestDto) {
        // check for duplicate order number
        orderRepository.findByOrderNumber(requestDto.getOrderNumber())
                .ifPresent(order -> {
                    throw new DuplicateOrderException("Order number already exists");
                });

        Order order = new Order(
                requestDto.getOrderNumber(),
                requestDto.getTotalAmount()
        );

        return mapToResponseDto(orderRepository.save(order));
    }

    @Override
    public List<OrderResponseDto> getAllOrders(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<Order> ordersPage = orderRepository.findAll(pageable);

        return ordersPage.getContent().stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    private OrderResponseDto mapToResponseDto(final Order order) {
        return OrderResponseDto.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .status(order.getStatus().name())
                .totalAmount(order.getTotalAmount())
                .createdDate(order.getCreatedDate())
                .build();
    }
}
