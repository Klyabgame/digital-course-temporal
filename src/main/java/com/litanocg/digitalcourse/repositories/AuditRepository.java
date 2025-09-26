package com.litanocg.digitalcourse.repositories;

import com.litanocg.digitalcourse.entities.Audit;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditRepository extends ReactiveCrudRepository<Audit, Long> {
}
