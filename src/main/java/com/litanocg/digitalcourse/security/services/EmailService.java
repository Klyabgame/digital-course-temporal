package com.litanocg.digitalcourse.security.services;

import com.litanocg.digitalcourse.security.configuration.EmailProps;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
public class EmailService {
    @Autowired
    private  JavaMailSender mailSender;

    @Autowired
    private EmailProps props;

    public Mono<Void> sendVerification(String to, String token) {
        System.out.println("to   = " + to  );
        return Mono.fromRunnable(() -> {
            String link = props.getFrontendVerifyUrl() + "?token=" + token;

            // Obtener username real del mail sender
            var impl = (org.springframework.mail.javamail.JavaMailSenderImpl) mailSender;
            String username = impl.getUsername();
            System.out.println("to   = " + username  );
            // Resolver FROM seguro
            String from = (props.getFrom() != null && !props.getFrom().isBlank())
                    ? props.getFrom()
                    : username; // usa el username si no hay from en props

            SimpleMailMessage m = new SimpleMailMessage();
            m.setFrom(from);
            m.setTo(to);
            m.setSubject("Verifica tu correo");
            m.setText("Hola!\n\nConfirma tu correo:\n" + link + "\n\nCódigo: " + token);
            mailSender.send(m);
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }

}


