package com.litanocg.digitalcourse.services;

import com.litanocg.digitalcourse.entities.CartItem;
import com.litanocg.digitalcourse.entities.dtos.CartItemDTO;
import com.litanocg.digitalcourse.entities.dtos.MessageResponse;
import com.litanocg.digitalcourse.entities.mappers.CartItemMapper;
import com.litanocg.digitalcourse.repositories.CartItemRepository;
import com.litanocg.digitalcourse.repositories.CartRepository;
import com.litanocg.digitalcourse.repositories.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
public class CartItemService {

    @Autowired
    private CartItemRepository cartItemRepository;
    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private CourseRepository courseRepository;

    private final CartItemMapper cartItemMapper = CartItemMapper.INSTANCE;

    public Flux<CartItemDTO> getAllCartItem(){
        return cartItemRepository.findAll().map(cartItemMapper::toDTO);
    }

    public Mono<CartItemDTO> CartItemById(Long id){
        return cartItemRepository.findById(id).map(cartItemMapper::toDTO)
        .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Carrito no encontrado")));
    }

    public Mono<CartItemDTO> createCartItem(CartItemDTO cartItemDTO) {
        /*return courseRepository.findById(cartItemDTO.getCourseID()) // Buscar el curso
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "El curso con ID " + cartItemDTO.getCourseID() + " no existe.")))
                .flatMap(course -> {
                    CartItem cartItem = cartItemMapper.toEntity(cartItemDTO); // Convertir DTO a entidad
                    cartItem.setItemUnitPrice(course.getCoursePrice()); // Asignar el precio del curso automáticamente
                    cartItem.setCreatedAt(LocalDateTime.now());
                    cartItem.setUpdatedAt(LocalDateTime.now());

                    return cartItemRepository.save(cartItem)
                            .map(cartItemMapper::toDTO);
                });*/


        return courseRepository.findById(cartItemDTO.getCourseID()) // Verificar si el curso existe
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "El curso con ID " + cartItemDTO.getCourseID() + " no existe.")))
                .flatMap(course -> cartItemRepository.findByCartIDAndCourseID(cartItemDTO.getCartID(), cartItemDTO.getCourseID()) // Buscar si ya existe en el carrito
                        .flatMap(existingCartItem -> {
                            // Si ya existe, aumentar la cantidad y actualizar la fecha
                            existingCartItem.setItemQuantity(existingCartItem.getItemQuantity() + cartItemDTO.getItemQuantity());
                            existingCartItem.setUpdatedAt(LocalDateTime.now());
                            return cartItemRepository.save(existingCartItem);
                        })
                        .switchIfEmpty(Mono.defer(() -> {
                            // Si no existe, crear uno nuevo
                            CartItem cartItem = cartItemMapper.toEntity(cartItemDTO);
                            cartItem.setItemUnitPrice(course.getCoursePrice()); // Asignar el precio del curso
                            cartItem.setCreatedAt(LocalDateTime.now());
                            cartItem.setUpdatedAt(LocalDateTime.now());
                            return cartItemRepository.save(cartItem);
                        }))
                )
                .map(cartItemMapper::toDTO);
    }

    /*public Mono<CartItemDTO> createCartItem(CartItemDTO cartItemDTO) {
        return courseRepository.findById(cartItemDTO.getCourseID()) // Buscar el curso
                .flatMap(course -> {
                    CartItem cartItem = cartItemMapper.toEntity(cartItemDTO);
                    cartItem.setItemUnitPrice(course.getCoursePrice());
                    cartItem.setCreatedAt(LocalDateTime.now());
                    cartItem.setUpdatedAt(LocalDateTime.now());
                    return cartItemRepository.save(cartItem).map(cartItemMapper::toDTO);
                })
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "El curso con ID " + cartItemDTO.getCourseID() + " no existe."))) // Asegurar que este error salte bien
                .onErrorResume(e -> {
                    e.printStackTrace(); // Imprimir error en la consola
                    return Mono.error(new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                            "Error al agregar el item al carrito", e));
                });
    }*/



    /*public Mono<CartItemDTO> updateCartItem(Long id, CartItemDTO cartItemDTO){
        return cartItemRepository.findById(id) // Buscar el CartItem
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "El item con ID " + id + " no existe.")))
                .flatMap(existingItem -> {
                    existingItem.setItemQuantity(cartItemDTO.getItemQuantity()); // Permitir actualizar solo la cantidad
                    existingItem.setItemUnitPrice(existingItem.getItemUnitPrice()); // Mantener el precio
                    return cartItemRepository.save(existingItem)
                            .map(cartItemMapper::toDTO);
                })
                .onErrorResume(e -> Mono.error(new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al actualizar el item")));
    }*/

    public Mono<CartItemDTO> updateCartItem(Long cartID, CartItemDTO cartItemDTO) {
        return cartItemRepository.findByCartIDAndCourseID(cartID, cartItemDTO.getCourseID()) // Buscar el CartItem en el carrito
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "El curso con ID " + cartItemDTO.getCourseID() + " no está en el carrito.")))
                .flatMap(existingCartItem -> {
                    existingCartItem.setItemQuantity(cartItemDTO.getItemQuantity()); // Actualizar cantidad
                    existingCartItem.setUpdatedAt(LocalDateTime.now()); // Actualizar fecha de modificación
                    return cartItemRepository.save(existingCartItem);
                })
                .map(cartItemMapper::toDTO);
    }


    public Mono<MessageResponse> deleteCartItem(Long id) {
        return cartRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "El ítem del carrito no existe.")))
                .flatMap(cart ->
                        cartRepository.delete(cart)
                                .thenReturn(new MessageResponse("El carrito fue eliminado correctamente"))
                );
    }


}
