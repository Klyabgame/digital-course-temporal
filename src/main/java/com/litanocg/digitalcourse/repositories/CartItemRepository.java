package com.litanocg.digitalcourse.repositories;

import com.litanocg.digitalcourse.entities.CartItem;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface CartItemRepository extends ReactiveCrudRepository<CartItem, Long> {
    Mono<CartItem> findByCartIDAndCourseID(Long cartID, Long courseID);
}
