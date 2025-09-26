package com.litanocg.digitalcourse.controllers;

import com.litanocg.digitalcourse.entities.dtos.CartItemDTO;
import com.litanocg.digitalcourse.entities.dtos.MessageResponse;
import com.litanocg.digitalcourse.services.CartItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Validated
@RestController
@RequestMapping("/cartitems")
public class CartItemController {

    @Autowired
    private CartItemService cartItemService;

    @GetMapping
    public Flux<CartItemDTO> getAllCartItem(){
        return cartItemService.getAllCartItem();
    }

    @GetMapping("/{id}")
    public Mono<CartItemDTO> CartItemById(@PathVariable Long id){
        return cartItemService.CartItemById(id);
    }

    @PostMapping
    public Mono<CartItemDTO> createdCarItem(@Validated @RequestBody CartItemDTO cartItem){
        return cartItemService.createCartItem(cartItem);
    }

    /*@PutMapping("/{id}")
    public Mono<CartItemDTO> updatedCartItem(@PathVariable Long id, @Validated @RequestBody CartItemDTO cartItem){
        return cartItemService.updateCartItem(id, cartItem);
    }*/

    @PutMapping("/{cartID}")
    public Mono<CartItemDTO> updateCartItem(@PathVariable Long cartID, @Validated @RequestBody CartItemDTO cartItem) {
        return cartItemService.updateCartItem(cartID, cartItem);
    }


    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<MessageResponse>> deletedCartItem(@PathVariable Long id){
        return cartItemService.deleteCartItem(id)
                .map(response -> {
                    if (response.getMessage().contains("no existe")) {
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                    }
                    return ResponseEntity.ok(response);
                });
    }

}
