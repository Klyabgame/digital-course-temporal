package com.litanocg.digitalcourse.security.services;

import com.litanocg.digitalcourse.repositories.UserRepository;
import com.litanocg.digitalcourse.security.model.UserPrincipal;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import org.springframework.beans.factory.annotation.Autowired;



@Service
@Primary
public class ReactiveUserDetailsServiceImpl implements ReactiveUserDetailsService {
    @Autowired
    private UserRepository userRepository;

   @Override
    public Mono<UserDetails> findByUsername(String username) {
        return userRepository.findByUserEmail(username)
                .map(user -> new UserPrincipal(user.getUserID()+"", user.getUserEmail(), user.getPasswordHash()));
    }

}
