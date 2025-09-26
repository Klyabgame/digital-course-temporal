package com.litanocg.digitalcourse.controllers;

import com.litanocg.digitalcourse.cloudinary.controllers.CloudinaryController;
import com.litanocg.digitalcourse.cloudinary.services.CloudinaryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CloudinaryControllerTest {

    @Mock
    CloudinaryService service;

    @InjectMocks
    CloudinaryController controller;

    @Test
    void upload_ok() throws Exception {

        byte[] bytes = "x".getBytes();

        when(service.upload(bytes, "folder", "pid"))
                .thenReturn(Mono.just(Map.of("secure_url", "https://.../ok.png")));

        Mono<ResponseEntity<Map<String,Object>>> resp = controller.upload(bytes, "folder", "pid");

        StepVerifier.create(resp)
                .assertNext(response ->{
                    assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();

                })

//        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
//        assertThat(resp.getBody()).containsEntry("secure_url", "https://.../ok.png");
    }
}