package com.litanocg.digitalcourse.services;

import com.litanocg.digitalcourse.entities.User;
import com.litanocg.digitalcourse.entities.dtos.UserDTO;
import com.litanocg.digitalcourse.repositories.UserRepository;
import com.litanocg.digitalcourse.security.services.EmailService;
import com.litanocg.digitalcourse.security.utils.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    UserRepository userRepository;
    @Mock
    PasswordEncoder passwordEncoder;
    @Mock
    EmailService emailService;
    @Mock
    JwtUtil jwtUtil;

    @InjectMocks
    UserService userService;

    @Test
    void createUser_enviaEmailYDevuelveDTO() {
        UserDTO in = new UserDTO();
        in.setUserEmail("a@b.com");
        in.setDocumentNumber("123");
        in.setPassword("pwd");

        when(userRepository.findByUserEmailOrDocumentNumber("a@b.com", "123")).thenReturn(Mono.empty());
        when(passwordEncoder.encode("pwd")).thenReturn("HASH");
        User saved = new User(); saved.setUserID(7L); saved.setUserEmail("a@b.com");
        when(userRepository.save(any(User.class))).thenReturn(Mono.just(saved));
        when(jwtUtil.generateEmailToken(7L)).thenReturn("tok");
        when(emailService.sendVerification("a@b.com", "tok")).thenReturn(Mono.empty());

        UserDTO out = userService.createUser(in).block();

        assertNotNull(out);
        assertEquals(7L, out.getUserID());
        verify(emailService).sendVerification("a@b.com", "tok");
    }

    @Test
    void createUser_emailFalla_igualDevuelveDTO() {
        UserDTO in = new UserDTO();
        in.setUserEmail("a@b.com"); in.setDocumentNumber("123"); in.setPassword("pwd");

        when(userRepository.findByUserEmailOrDocumentNumber("a@b.com", "123")).thenReturn(Mono.empty());
        when(passwordEncoder.encode("pwd")).thenReturn("HASH");
        User saved = new User(); saved.setUserID(7L); saved.setUserEmail("a@b.com");
        when(userRepository.save(any(User.class))).thenReturn(Mono.just(saved));
        when(jwtUtil.generateEmailToken(7L)).thenReturn("tok");
        when(emailService.sendVerification(anyString(), anyString())).thenReturn(Mono.error(new RuntimeException("SMTP")));

        UserDTO out = userService.createUser(in).block();

        assertNotNull(out);
        assertEquals(7L, out.getUserID());
        // falló el envío, pero no el registro
    }
}
