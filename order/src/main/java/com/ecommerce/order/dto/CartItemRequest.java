package com.ecommerce.order.dto;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class CartItemRequest {
    private Long productId;
    private int quantity;
}
