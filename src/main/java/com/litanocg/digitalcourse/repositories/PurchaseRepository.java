package com.litanocg.digitalcourse.repositories;

import com.litanocg.digitalcourse.entities.Purchase;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PurchaseRepository extends ReactiveCrudRepository<Purchase, Long> {
}
