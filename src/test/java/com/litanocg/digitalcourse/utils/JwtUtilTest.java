package com.litanocg.digitalcourse.utils;

import com.litanocg.digitalcourse.security.utils.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
public class JwtUtilTest {

    private JwtUtil jwt;

    @BeforeEach
    void setup() {
        // secreto base64 de 32 bytes (ejemplo)
        String secret = "oH6VyzTGLJp5/QkTktV/Z49Ma2Gz6x5c3KHtIOH7bP4=";
        // construimos a mano el util con valores fijos (sin Spring)
        jwt = new JwtUtil(secret,  Duration.ofHours(24)); // si tu constructor es distinto, adapta
    }

    @Test
    void generateAndParseEmailToken() {
        String token= jwt.generateEmailToken(123l);
        Long sub=jwt.parseEmailSubject(token);
        assertEquals(123l,sub);
    }

    @Test
    void parseEmailSubjectErrorToken(){
        String token= jwt.generateEmailToken(1l);
        String errorToken=token.substring(0,token.length()-2) + "xx";
        assertThrows(Exception.class,() -> jwt.parseEmailSubject(errorToken));
    }
}
