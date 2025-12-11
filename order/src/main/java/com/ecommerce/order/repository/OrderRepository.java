package com.ecommerce.order.repository;

import com.ecommerce.order.model.entity.Order;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<@NonNull Order, @NonNull Long> {
}
