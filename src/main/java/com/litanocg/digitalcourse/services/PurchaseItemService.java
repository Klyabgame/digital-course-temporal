package com.litanocg.digitalcourse.services;

import com.litanocg.digitalcourse.entities.PurchaseItem;
import com.litanocg.digitalcourse.entities.dtos.MessageResponse;
import com.litanocg.digitalcourse.entities.dtos.PurchaseItemDTO;
import com.litanocg.digitalcourse.entities.mappers.PurchaseItemMapper;
import com.litanocg.digitalcourse.repositories.PurchaseItemRepository;
import com.litanocg.digitalcourse.repositories.PurchaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class PurchaseItemService {

    @Autowired
    private PurchaseItemRepository purchaseItemRepository;

    @Autowired
    private PurchaseRepository purchaseRepository;

    private final PurchaseItemMapper purchaseItemMapper = PurchaseItemMapper.INSTANCE;

    public Flux<PurchaseItem> getAllPurchaseItems() {
        return purchaseItemRepository.findAll();
    }

    public Mono<PurchaseItemDTO> getPurchaseItemById(Long id) {
        return purchaseItemRepository.findById(id)
                .map(purchaseItemMapper::toDTO)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "El ítem de compra no existe")));
    }

    public Mono<PurchaseItemDTO> createPurchaseItem(PurchaseItemDTO purchaseItemDTO) {
        return purchaseRepository.existsById(purchaseItemDTO.getPurchaseID())
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "La compra no existe."));
                    }
                    PurchaseItem purchaseItem = purchaseItemMapper.toEntity(purchaseItemDTO);
                    return purchaseItemRepository.save(purchaseItem).map(purchaseItemMapper::toDTO);
                });
    }

    /*public Mono<PurchaseItemDTO> updatePurchaseItem(Long id, PurchaseItemDTO purchaseItemDTO) {
        return purchaseItemRepository.findById(id)
                .flatMap(existingPurchaseItem -> {
                    purchaseItemMapper.updatePurchaseItemFromDTO(purchaseItemDTO, existingPurchaseItem);
                    return purchaseItemRepository.save(existingPurchaseItem).map(purchaseItemMapper::toDTO);
                });
    }*/


    public Mono<PurchaseItemDTO> updatePurchaseItem(Long id, PurchaseItemDTO purchaseItemDTO) {
        return purchaseItemRepository.findById(id)
                .flatMap(existingPurchaseItem -> {
                    // Si el DTO no envía un nuevo couponID, mantenemos el anterior
                    Long oldCouponID = existingPurchaseItem.getCouponID();

                    purchaseItemMapper.updatePurchaseItemFromDTO(purchaseItemDTO, existingPurchaseItem);

                    if (purchaseItemDTO.getCouponID() == null) {
                        existingPurchaseItem.setCouponID(oldCouponID);
                    }

                    return purchaseItemRepository.save(existingPurchaseItem)
                            .map(purchaseItemMapper::toDTO);
                });
    }

    public Mono<MessageResponse> deletePurchaseItem(Long id) {
        return purchaseItemRepository.findById(id)
                .flatMap(purchaseItem ->
                        purchaseItemRepository.delete(purchaseItem)
                                .thenReturn(new MessageResponse("El ítem de compra fue eliminado correctamente"))
                )
                .switchIfEmpty(Mono.defer(() -> Mono.just(new MessageResponse("El ítem de compra con ID " + id + " no existe"))));
    }

}
