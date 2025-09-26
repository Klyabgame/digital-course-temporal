package com.litanocg.digitalcourse.controllers;

import com.litanocg.digitalcourse.cloudinary.services.CloudinaryService;
import com.litanocg.digitalcourse.entities.dtos.UserDTO;
import com.litanocg.digitalcourse.services.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.buffer.DefaultDataBuffer;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.awt.image.DataBuffer;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;



@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    CloudinaryService cloudinaryService;

    @Mock
    UserService userService;

    @InjectMocks
    UserController controller; // SIN contexto de Spring

    @Test
    void uploadImage_ok() throws Exception {
        // arrange
        long id = 99L;
        byte[] bytes = "imagen-binaria".getBytes(StandardCharsets.UTF_8);

        // 1) envolver los bytes a DataBuffer (compatible con todas las versiones)
        DefaultDataBuffer buf = DefaultDataBufferFactory.sharedInstance.wrap(ByteBuffer.wrap(bytes));
//        DataBuffer buf = DefaultDataBufferFactory.sharedInstance.wrap(ByteBuffer.wrap(bytes));

        // 2) mock de FilePart.content() -> Flux<DataBuffer>
        FilePart filePart = mock(FilePart.class);
        doReturn(Flux.just(buf)).when(filePart).content();

        // 3) mock Cloudinary (devuelve secure_url)
        String url = "https://res.cloudinary.com/demo/image/upload/abc.png";
        when(cloudinaryService.upload(bytes, "curso-digital/users", String.valueOf(id)))
                .thenReturn(Map.of("secure_url", url));

        // 4) mock UserService.updateUserImage
        UserDTO dto = new UserDTO(); dto.setUserID(id); dto.setUserImageUrl(url);
        when(userService.updateUserImage(id, url)).thenReturn(Mono.just(dto));

        // act
        ResponseEntity<UserDTO> response = controller.uploadImage(id, filePart).block();

        // assert
        assertThat(response).isNotNull();
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getUserImageUrl()).isEqualTo(url);

        verify(cloudinaryService).upload(bytes, "curso-digital/users", String.valueOf(id));
        verify(userService).updateUserImage(id, url);
        verifyNoMoreInteractions(cloudinaryService, userService);
    }

    @Test
    void uploadImage_cloudinaryFalla_devuelve500() throws Exception {
        Long id = 9L;
        byte[] bytes = "bin".getBytes();

        FilePart filePart = mock(FilePart.class);
        DefaultDataBuffer buf = DefaultDataBufferFactory.sharedInstance.wrap(ByteBuffer.wrap(bytes));
        when(filePart.content()).thenReturn(Flux.just(buf));

        when(cloudinaryService.upload(bytes, "curso-digital/users", String.valueOf(id)))
                .thenThrow(new IOException("boom"));

        ResponseEntity<UserDTO> response = controller.uploadImage(id, filePart).block();

        assertThat(response).isNotNull();
        assertThat(response.getStatusCode().is5xxServerError()).isTrue();
        assertThat(response.getBody()).isNull();

        verify(cloudinaryService).upload(bytes, "curso-digital/users", String.valueOf(id));
        verifyNoInteractions(userService);
    }

    @Test
    void verify_ok() {
        // arrange
        when(userService.validateToken("tok")).thenReturn(10L);
        var dto = new UserDTO(); dto.setUserID(10L);
        when(userService.getUserById(10L)).thenReturn(Mono.just(dto));
        when(userService.updateUser(eq(10L), any(UserDTO.class))).thenReturn(Mono.just(dto));

        // act
        String body = controller.verifyEmail("tok").block();

        // assert
        assertEquals("Email verificado correctamente ✅", body);
        verify(userService).validateToken("tok");
        verify(userService).getUserById(10L);
        verify(userService).updateUser(eq(10L), any(UserDTO.class));
        verifyNoMoreInteractions(userService);
    }

    @Test
    void verify_tokenInvalido() {
        // arrange
        when(userService.validateToken("bad")).thenThrow(new RuntimeException("invalid"));

        // act
        String body = controller.verifyEmail("bad").block();

        // assert
        assertEquals("Token inválido o expirado ❌", body);
        verify(userService).validateToken("bad");
        verifyNoMoreInteractions(userService);
    }
}
