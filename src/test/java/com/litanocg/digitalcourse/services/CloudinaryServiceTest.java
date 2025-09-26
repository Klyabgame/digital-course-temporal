package com.litanocg.digitalcourse.services;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import com.litanocg.digitalcourse.cloudinary.services.CloudinaryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class CloudinaryServiceTest {

    @Mock
    Cloudinary cloudinary;

    @Mock
    Uploader uploader;

    @InjectMocks
    CloudinaryService service;

    @Test
    void upload_ok_devuelveMapa() throws Exception {
        byte[] bytes = "img".getBytes();
        when(cloudinary.uploader()).thenReturn(uploader);
        when(uploader.upload(eq(bytes), any(Map.class)))
                .thenReturn(Map.of("secure_url", "https://res.cloudinary.com/demo/image/upload/v1/pic.png"));

        Mono<Map<String,Object>> result = service.upload(bytes, "folder/sub", "123");

        assertThat(result).isNotNull();
        StepVerifier.create(result.map(res -> (String) res.get("secure_url")))
                .expectNext("https://res.cloudinary.com/demo/image/upload/v1/pic.png")
                .verifyComplete();
//        assertThat(result.get("secure_url")).isEqualTo("https://res.cloudinary.com/demo/image/upload/v1/pic.png");
    }
}
