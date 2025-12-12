package com.ecommerce.order.dto.event;

import com.ecommerce.order.dto.OrderItemDto;
import com.ecommerce.order.model.enums.OrderStatus;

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
