package com.litanocg.digitalcourse.repositories;

import com.litanocg.digitalcourse.entities.Cart;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CartRepository extends ReactiveCrudRepository<Cart, Long> {
}
