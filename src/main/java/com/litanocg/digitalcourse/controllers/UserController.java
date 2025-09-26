package com.litanocg.digitalcourse.controllers;

import com.litanocg.digitalcourse.cloudinary.services.CloudinaryService;
import com.litanocg.digitalcourse.entities.User;
import com.litanocg.digitalcourse.entities.dtos.UserDTO;
import com.litanocg.digitalcourse.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Validated
@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;


    @GetMapping
    public Flux<User> getAllUsers() {
        return userService.getAllUsers();
    }
    @GetMapping("/{id}")
    public Mono<ResponseEntity<UserDTO>> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(ResponseEntity::ok);
    }

    @PostMapping
    public Mono<ResponseEntity<UserDTO>> createUser(@Validated @RequestBody UserDTO user) {
        return userService.createUser(user)
                .map(ResponseEntity.status(HttpStatus.CREATED)::body);
    }

    @PutMapping(path = "/{id}/uploadImage", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<ResponseEntity<UserDTO>> uploadImage(@PathVariable Long id, @RequestPart("file") FilePart file) {

        return userService.updateUserImage(id,file)
                .map(ResponseEntity::ok);

    };

    @PutMapping("/{id}")
    public Mono<ResponseEntity<UserDTO>> updateUser(@PathVariable Long id,@Validated @RequestBody UserDTO user) {
        return userService.updateUser(id, user)
                .map(ResponseEntity::ok);
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deleteUser(@PathVariable Long id) {
        return userService.deleteUser(id)
                .map(ResponseEntity::ok);
    }


    @GetMapping("/verify")
    public Mono<String> verifyEmail(@RequestParam String token) {
        System.out.println("token = " + token);
        return Mono.fromCallable(() -> userService.validateToken(token)) // puede lanzar si el token no es válido
                .flatMap(userId ->
                        userService.getUserById(userId)
                                .flatMap(userDto -> {
                                    userDto.setEmailVerified(true);
                                    return userService.updateUser(userId, userDto);
                                })
                )
                .thenReturn("Email verificado correctamente ✅")
                .onErrorResume(e -> Mono.just("Token inválido o expirado ❌"));
    }


}