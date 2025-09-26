package com.litanocg.digitalcourse.repositories;

import com.litanocg.digitalcourse.entities.DocumentType;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentTypeRepository extends ReactiveCrudRepository<DocumentType, Long> {
}
