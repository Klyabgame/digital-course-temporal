package com.litanocg.digitalcourse.repositories;

import com.litanocg.digitalcourse.entities.User;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface UserRepository extends ReactiveCrudRepository<User, Long> {
    Mono<User> findByUserEmail(String userEmail);
    Mono<User> findByUserEmailOrDocumentNumber(String userEmail, String documentNumber);

}