package com.ecommerce.order.service.impl;

import com.ecommerce.order.client.UserServiceClient;
import com.ecommerce.order.dto.CartItemResponse;
import com.ecommerce.order.dto.OrderItemDto;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.dto.UserResponse;
import com.ecommerce.order.dto.event.OrderEventDto;
import com.ecommerce.order.exception.NotFoundException;
import com.ecommerce.order.model.entity.*;
import com.ecommerce.order.model.enums.OrderStatus;
import com.ecommerce.order.repository.OrderRepository;
import com.ecommerce.order.service.CartService;
import com.ecommerce.order.service.OrderService;
import com.ecommerce.order.model.entity.Order;
import com.ecommerce.order.model.entity.OrderItem;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    private final CartService cartService;

    private final UserServiceClient userServiceClient;

    private final StreamBridge streamBridge;

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.name}")
    private String exchangeName;

    @Value("${rabbitmq.routing.key}")
    private String routingKey;

    @Transactional
    @Override
    public OrderResponse createOrder(String userId) {

       List<CartItemResponse> cartItemResponseList = cartService.getCartItems(userId);

       if(cartItemResponseList.isEmpty()){
           throw new NotFoundException("Cart is empty");
       }

        UserResponse user = userServiceClient.getUserById(userId);

        BigDecimal totalPrice = cartItemResponseList
                .stream()
                .map(CartItemResponse::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = new Order();
        order.setUserId(user.getId());
        order.setStatus(OrderStatus.CONFIRMED);
        order.setAmount(totalPrice);

        List<OrderItem> orderItems = cartItemResponseList
                .stream()
                .map((item) -> new OrderItem(
                        null,
                        item.getProductId(),
                        item.getQuantity(),
                        item.getPrice(),
                        order
                ))
                .toList();

        order.setItems(orderItems);

       Order savedOrder = orderRepository.save(order);

       cartService.clearCart(user.getId());

       streamBridge.send("order-out-0",  new OrderEventDto(
               savedOrder.getId(),
               savedOrder.getUserId(),
               savedOrder.getStatus(),
               savedOrder.getAmount(),
               savedOrder.getItems().stream()
                       .map((orderItem -> new OrderItemDto(
                               orderItem.getId(),
                               orderItem.getProductId(),
                               orderItem.getQuantity(),
                               orderItem.getPrice(),
                               orderItem.getPrice().multiply(new BigDecimal(orderItem.getQuantity()))
                       ))).toList(),
               savedOrder.getCreatedAt()
       ));

       rabbitTemplate.convertAndSend(exchangeName, routingKey,
               new OrderEventDto(
                       savedOrder.getId(),
                       savedOrder.getUserId(),
                       savedOrder.getStatus(),
                       savedOrder.getAmount(),
                       savedOrder.getItems().stream()
                       .map((orderItem -> new OrderItemDto(
                               orderItem.getId(),
                               orderItem.getProductId(),
                               orderItem.getQuantity(),
                               orderItem.getPrice(),
                               orderItem.getPrice().multiply(new BigDecimal(orderItem.getQuantity()))
                       ))).toList(),
                       savedOrder.getCreatedAt()
               )
       );

        return mapToOrderResponse(savedOrder);
    }

    private OrderResponse mapToOrderResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getAmount(),
                order.getStatus(),
                order.getItems().stream()
                        .map((orderItem -> new OrderItemDto(
                              orderItem.getId(),
                               orderItem.getProductId(),
                               orderItem.getQuantity(),
                               orderItem.getPrice(),
                                orderItem.getPrice().multiply(new BigDecimal(orderItem.getQuantity()))
                        ))).toList(),
                order.getCreatedAt()
        );
    }
}
