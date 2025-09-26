package com.litanocg.digitalcourse.services;

import com.litanocg.digitalcourse.security.configuration.EmailProps;
import com.litanocg.digitalcourse.security.services.EmailService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    // 👇 Importante: mockea la implementación concreta
    @Mock JavaMailSenderImpl mailSender;

    @Mock EmailProps props;

    @InjectMocks EmailService emailService;

    @Test
    void sendVerification_enviaCorreo() {
        String to = "destino@dominio.com";
        String token = "abc";

        // Stubs necesarios
        when(props.getFrontendVerifyUrl()).thenReturn("http://app.test/verify");
        when(props.getFrom()).thenReturn("no-reply@app.test");
        when(mailSender.getUsername()).thenReturn("smtp-user@app.test");

        // Ejecuta
        emailService.sendVerification(to, token).block();

        // Verifica: usa matcher TIPADO para evitar ambigüedad de send(...)
        verify(mailSender, times(1)).send(any(SimpleMailMessage.class));
    }
}
