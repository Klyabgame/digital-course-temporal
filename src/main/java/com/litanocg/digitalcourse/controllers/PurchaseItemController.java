package com.litanocg.digitalcourse.controllers;

import com.litanocg.digitalcourse.entities.PurchaseItem;
import com.litanocg.digitalcourse.entities.dtos.MessageResponse;
import com.litanocg.digitalcourse.entities.dtos.PurchaseItemDTO;
import com.litanocg.digitalcourse.services.PurchaseItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Validated
@RestController
@RequestMapping({"/purchaseitems"})
public class PurchaseItemController {

    @Autowired
    private PurchaseItemService purchaseItemService;

    @GetMapping
    public Flux<PurchaseItem> getAllPurchaseItems() {
        return purchaseItemService.getAllPurchaseItems();
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<PurchaseItemDTO>> getPurchaseItemById(@PathVariable Long id) {
        return purchaseItemService.getPurchaseItemById(id)
                .map(ResponseEntity::ok)
                .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()));
    }

    @PostMapping
    public Mono<PurchaseItemDTO> createPurchaseItem(@Validated @RequestBody PurchaseItemDTO purchaseItemDTO) {
        return purchaseItemService.createPurchaseItem(purchaseItemDTO);
    }

    @PutMapping("/{id}")
    public Mono<ResponseEntity<PurchaseItemDTO>> updatePurchaseItem(@PathVariable Long id, @RequestBody PurchaseItemDTO purchaseItemDTO) {
        return purchaseItemService.updatePurchaseItem(id, purchaseItemDTO)
                .map(ResponseEntity::ok)
                .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()));
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<MessageResponse>> deletePurchaseItem(@PathVariable Long id) {
        return purchaseItemService.deletePurchaseItem(id)
                .map(response -> ResponseEntity.ok(response));
    }

}
