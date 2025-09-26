package com.litanocg.digitalcourse.controllers;

import com.litanocg.digitalcourse.entities.Purchase;
import com.litanocg.digitalcourse.entities.dtos.MessageResponse;
import com.litanocg.digitalcourse.entities.dtos.PurchaseDTO;
import com.litanocg.digitalcourse.services.PurchaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Validated
@RestController
@RequestMapping("/purchases")
public class PurchasesController {

    @Autowired
    private PurchaseService purchaseService;

    @GetMapping
    public Flux<Purchase> getAllPurchases() {
        return purchaseService.getAllPurchases();
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<PurchaseDTO>> getPurchaseById(@PathVariable Long id) {
        return purchaseService.getPurchaseById(id)
                .map(ResponseEntity::ok)
                .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()));
    }

    @PostMapping
    public Mono<PurchaseDTO> createPurchase(@Validated @RequestBody PurchaseDTO purchaseDTO) {
        return purchaseService.createPurchase(purchaseDTO);
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<PurchaseDTO>> updatePurchase(@PathVariable Long id, @RequestBody PurchaseDTO purchaseDTO) {
        return purchaseService.updatePurchase(id, purchaseDTO)
                .map(ResponseEntity::ok)
                .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()));
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<MessageResponse>> deletePurchase(@PathVariable Long id) {
        return purchaseService.deletePurchase(id)
                .map(response -> {
                    if (response.getMessage().contains("no existe")) {
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                    }
                    return ResponseEntity.ok(response);
                });
    }
}
