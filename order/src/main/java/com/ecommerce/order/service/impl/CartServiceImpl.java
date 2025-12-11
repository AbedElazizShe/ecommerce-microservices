package com.ecommerce.order.service.impl;

import com.ecommerce.order.client.ProductServiceClient;
import com.ecommerce.order.client.UserServiceClient;
import com.ecommerce.order.dto.CartItemRequest;
import com.ecommerce.order.dto.CartItemResponse;
import com.ecommerce.order.dto.ProductResponse;
import com.ecommerce.order.dto.UserResponse;
import com.ecommerce.order.exception.InternalException;
import com.ecommerce.order.exception.ProductQuantityException;
import com.ecommerce.order.model.entity.CartItem;
import com.ecommerce.order.repository.CartItemRepository;
import com.ecommerce.order.service.CartService;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class CartServiceImpl implements CartService {

    private final CartItemRepository cartItemRepository;

    private final ModelMapper modelMapper;

    private final ProductServiceClient productServiceClient;

    private final UserServiceClient userServiceClient;

    int attempts = 0;

//    @CircuitBreaker(name = "productService", fallbackMethod = "addToCartFallback")
    @Retry(name = "retryBreaker", fallbackMethod = "addToCartFallback")
    @Override
    public void addToCart(String userId, CartItemRequest cartItemRequest) {
        System.out.println("attempt count: " + ++attempts);

        ProductResponse product = productServiceClient.getProductById(cartItemRequest.getProductId());
        if(product.getStockQuantity() < cartItemRequest.getQuantity()) {
            throw new ProductQuantityException("Product quantity exceeds stock quantity");
        }

        UserResponse user = userServiceClient.getUserById(userId);

        CartItem existingCartItem = cartItemRepository.findByUserIdAndProductId(user.getId(), cartItemRequest.getProductId());

        if(existingCartItem != null) {
            existingCartItem.setQuantity(existingCartItem.getQuantity() + cartItemRequest.getQuantity());
            existingCartItem.setPrice(product.getPrice());
            cartItemRepository.save(existingCartItem);
        } else {
            CartItem cartItem = new CartItem();
            cartItem.setUserId(user.getId());
            cartItem.setProductId(cartItemRequest.getProductId());
            cartItem.setQuantity(cartItemRequest.getQuantity());
            cartItem.setPrice(product.getPrice());
            cartItemRepository.save(cartItem);
        }
    }

    public void addToCartFallback(String userId, CartItemRequest cartItemRequest, Exception exception) {
        throw new InternalException("Failed to complete the request, try again later");
    }

    @Transactional
    @Override
    public void removeFromCart(String userId, Long productId) {
        ProductResponse product = productServiceClient.getProductById(productId);

        UserResponse user = userServiceClient.getUserById(userId);

        CartItem cartItem = cartItemRepository
                .findByUserIdAndProductId(user.getId(), product.getId());

        if(cartItem != null) {
            cartItemRepository.delete(cartItem);
        }

    }

    @Override
    public List<CartItemResponse> getCartItems(String userId) {
        UserResponse user = userServiceClient.getUserById(userId);


        List<CartItem> items = cartItemRepository.findAllByUserId(user.getId());

        return items
                .stream()
                .map((item) -> modelMapper.map(item, CartItemResponse.class))
                .collect(Collectors.toList());
    }

    @Override
    public void clearCart(String userId) {
        UserResponse user = userServiceClient.getUserById(userId);

        cartItemRepository.deleteByUserId(user.getId());

    }
}
