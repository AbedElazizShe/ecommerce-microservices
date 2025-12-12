package com.ecommerce.notification.dto;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderEventDto(
        Long orderId,
        String userId,
        OrderStatus status,
        BigDecimal totalAmount,
        List<OrderItemDto> orderItems,
        LocalDateTime createdAt
) {
}
