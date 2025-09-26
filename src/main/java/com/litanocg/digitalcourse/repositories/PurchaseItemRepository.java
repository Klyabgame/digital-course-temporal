package com.litanocg.digitalcourse.repositories;

import com.litanocg.digitalcourse.entities.PurchaseItem;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PurchaseItemRepository extends ReactiveCrudRepository<PurchaseItem, Long> {
}
