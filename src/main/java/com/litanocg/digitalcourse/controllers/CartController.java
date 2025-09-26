package com.litanocg.digitalcourse.controllers;

import com.litanocg.digitalcourse.entities.dtos.CartDTO;
import com.litanocg.digitalcourse.entities.dtos.MessageResponse;
import com.litanocg.digitalcourse.services.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Validated
@RestController
@RequestMapping("/carts")
public class CartController {

    @Autowired
    private CartService cartService;

    @GetMapping
    public Flux<CartDTO> getAllCart(){
        return cartService.getAllCarts();
    }

    @GetMapping("/{id}")
    public Mono<CartDTO> getCartById(@PathVariable Long id){
        return cartService.getCartById(id);
    }

    @PostMapping
    public Mono<CartDTO> createdCart(@Validated @RequestBody CartDTO cart){
        return cartService.createCart(cart);
    }

    @PutMapping("/{id}")
    public Mono<CartDTO> updatedCart(@PathVariable Long id, @Validated @RequestBody CartDTO cart){
        return cartService.updateCart(id, cart);
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<MessageResponse>> deleteCart(@PathVariable Long id) {
        return cartService.deleteCart(id)
                .map(response -> {
                    if (response.getMessage().contains("no existe")) {
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                    }
                    return ResponseEntity.ok(response);
                });
    }

}
