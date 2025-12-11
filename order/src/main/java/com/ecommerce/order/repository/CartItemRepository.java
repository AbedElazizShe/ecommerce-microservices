package com.ecommerce.order.repository;

import com.ecommerce.order.model.entity.CartItem;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CartItemRepository extends JpaRepository<@NonNull CartItem, @NonNull Long> {

    CartItem findByUserIdAndProductId(@NonNull String userId, @NonNull Long productId);

    void deleteByUserIdAndProductId(@NonNull String userId, @NonNull Long productId);

    List<@NonNull CartItem> findAllByUserId(@NonNull String userId);

    void deleteByUserId(String userId);
}
