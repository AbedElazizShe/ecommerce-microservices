package com.ecommerce.user.repository;

import com.ecommerce.user.model.entity.User;
import org.jspecify.annotations.NonNull;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends MongoRepository<@NonNull User, @NonNull String> {
}
