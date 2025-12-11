package com.ecommerce.order.dto;

import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Data
@RequiredArgsConstructor
public class CartItemResponse {

    private Long productId;
    private Integer quantity;
    private BigDecimal price;
}
