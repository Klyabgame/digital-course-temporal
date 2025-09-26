package com.litanocg.digitalcourse.services;

import com.litanocg.digitalcourse.entities.Cart;
import com.litanocg.digitalcourse.entities.Category;
import com.litanocg.digitalcourse.entities.dtos.CartDTO;
import com.litanocg.digitalcourse.entities.dtos.MessageResponse;
import com.litanocg.digitalcourse.entities.mappers.CartMapper;
import com.litanocg.digitalcourse.repositories.CartRepository;
import com.litanocg.digitalcourse.repositories.CourseRepository;
import com.litanocg.digitalcourse.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;

    private final CartMapper cartMapper = CartMapper.INSTANCE;

    public Flux<CartDTO> getAllCarts (){
        return cartRepository.findAll().map(cartMapper::toDTO);
    }

    public Mono<CartDTO> getCartById (Long id){
        return cartRepository.findById(id).map(cartMapper::toDTO)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Carrito no encontrado")));
    }

    public Mono<CartDTO> createCart(CartDTO cartDTO) {
        return userRepository.existsById(cartDTO.getUserID())  // Verifica si el usuario existe
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "El usuario no existe"));
                    }
                    // Usamos el mapper y dejamos que la BD genere cartID
                    Cart cart = cartMapper.toEntity(cartDTO);
                    return cartRepository.save(cart);
                })
                .map(cartMapper::toDTO); // Convertimos a DTO antes de retornar
    }

    public Mono<CartDTO> updateCart(Long id, CartDTO cartDTO) {
        return cartRepository.findById(id) // Buscar el carrito en la BD
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "El carrito con ID " + id + " no existe.")))
                .flatMap(existingCart -> {
                    existingCart.setUserID(cartDTO.getUserID()); // Actualizar campos del carrito (según el modelo)
                    existingCart.setCartStatus(cartDTO.getCartStatus());
                    return cartRepository.save(existingCart) // Guardar cambios en la BD
                            .map(cartMapper::toDTO); // Convertir a DTO antes de retornar
                });
    }

    public Mono<MessageResponse> deleteCart(Long id) {
        return cartRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Carrito no encontrado")))
                .flatMap(cart ->
                        cartRepository.delete(cart)
                                .thenReturn(new MessageResponse("El carrito fue eliminado correctamente"))
                );
    }






}
