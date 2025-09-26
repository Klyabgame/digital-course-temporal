package com.litanocg.digitalcourse.services;

import com.litanocg.digitalcourse.cloudinary.services.CloudinaryService;
import com.litanocg.digitalcourse.entities.User;
import com.litanocg.digitalcourse.entities.dtos.UserDTO;
import com.litanocg.digitalcourse.entities.mappers.UserMapper;
import com.litanocg.digitalcourse.exception.UserNotFoundException;
import com.litanocg.digitalcourse.repositories.UserRepository;
import com.litanocg.digitalcourse.security.services.EmailService;
import com.litanocg.digitalcourse.security.utils.JwtUtil;
import com.litanocg.digitalcourse.utils.ImageUrlDefault;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.security.Key;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Date;

@Service
public class UserService {


    private final CloudinaryService cloudinaryService;
    private final EmailService emailService;
    private final JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final UserMapper userMapper = UserMapper.INSTANCE;

    public UserService(CloudinaryService cloudinaryService, EmailService emailService, JwtUtil jwtUtil) {
        this.cloudinaryService = cloudinaryService;
        this.emailService = emailService;
        this.jwtUtil = jwtUtil;
    }


    public Flux<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Mono<UserDTO> getUserById(Long id) {
        return userRepository.findById(id)
                .map(userMapper::toDTO)
                .switchIfEmpty(Mono.error(new UserNotFoundException("User not found with id " + id)));

    }

    public Mono<UserDTO> createUser(UserDTO userDTO) {
        return userRepository.findByUserEmailOrDocumentNumber(userDTO.getUserEmail(), userDTO.getDocumentNumber())
                .flatMap(existingUser -> Mono.<UserDTO>error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "User already exists with email or document number")))
                .switchIfEmpty(Mono.defer(() -> {
                    String hashedPassword = passwordEncoder.encode(userDTO.getPassword());
                    User user = userMapper.toEntity(userDTO);
                    user.setPasswordHash(hashedPassword);

                    if(user.getUserImageUrl() == null || user.getUserImageUrl().isBlank()){
                        user.setUserImageUrl(ImageUrlDefault.defaultUserImage);
                    }
                    return userRepository.save(user)
                            .flatMap(saved -> {
                                // 👇 generar token y enviar email
                                String token = generateToken(saved.getUserID());
                                return emailService.sendVerification(saved.getUserEmail(), token)
                                        .thenReturn(userMapper.toDTO(saved))
                                        .onErrorResume(e->{
                                            System.out.println("error al enviar el email de verificacion " + e);
                                            return  Mono.just(userMapper.toDTO(saved));
                                        });
                            });

//                    return userRepository.save(user)
//                            .map(userMapper::toDTO);
                }))
                .onErrorResume(e -> {
                    if (e instanceof ResponseStatusException) {
                        return Mono.error(e); // Ya está bien definido, reenvíalo tal cual.
                    }
                    // Cualquier otro error inesperado se convierte en un INTERNAL_SERVER_ERROR.
                    return Mono.error(new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "An internal error occurred"));
                });
    }



    public Mono<UserDTO> updateUser(Long id, UserDTO userDTO) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new UserNotFoundException("User not found for id: " + id)))
                .flatMap(existingUser -> {
                    userMapper.updateUserFromDTO(userDTO, existingUser);
                    return userRepository.save(existingUser)
                            .map(userMapper::toDTO)
                            .switchIfEmpty(Mono.error(new UserNotFoundException("User not Updated with id: " + id)));
                });
    }

    public Mono<Void> deleteUser(Long id) {
        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new UserNotFoundException("User not found for id: " + id)))
                .flatMap(existingUser -> {
                    existingUser.setStatusUpdatedAt(LocalDateTime.now());
                    existingUser.setStatusRegistry("Inactive");
                    return userRepository.save(existingUser)
                            .switchIfEmpty(Mono.error(new UserNotFoundException("User not deleted with id: " + id)));
                })
                .then();
    }

    public Mono<UserDTO> updateUserImage(Long id, FilePart file) {


        return userRepository.findById(id)
                .switchIfEmpty(Mono.error(new UserNotFoundException("User not found for id: " + id)))
                .zipWith(extractImageBytes(file))
                .flatMap(tuple ->{

                    User user= tuple.getT1();
                    byte[] imageBytes=tuple.getT2();

                    return  cloudinaryService.upload(imageBytes,"curso-digital/users", String.valueOf(id))
                            .map(res ->(String) res.get("secure_url"))
                            .flatMap(url->{
                                user.setUserImageUrl(url);
                                return userRepository.save(user);
                            });
                })
                .map(userMapper::toDTO);

    }

    private Mono<byte[]> extractImageBytes(FilePart file){

        return DataBufferUtils.join(file.content())
                .map(buf ->{
                    byte[] bytes= new byte[buf.readableByteCount()];
                    buf.read(bytes);
                    DataBufferUtils.release(buf);
                    return bytes;
                });
    }

    //TOKENS - EMAIL-VERIFIED
    public String generateToken(Long userId) {
        return jwtUtil.generateEmailToken(userId);
    }

    public Long validateToken(String token) {
        return jwtUtil.parseEmailSubject(token);
    }




}

