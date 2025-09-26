package com.litanocg.digitalcourse.services;

import com.litanocg.digitalcourse.entities.Purchase;
import com.litanocg.digitalcourse.entities.dtos.MessageResponse;
import com.litanocg.digitalcourse.entities.dtos.PurchaseDTO;
import com.litanocg.digitalcourse.entities.mappers.PurchaseMapper;
import com.litanocg.digitalcourse.repositories.PurchaseRepository;
import com.litanocg.digitalcourse.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class PurchaseService {

    @Autowired
    private PurchaseRepository purchaseRepository;

    @Autowired
    private UserRepository userRepository;

    private final PurchaseMapper purchaseMapper = PurchaseMapper.INSTANCE;

    public Flux<Purchase> getAllPurchases(){
        return purchaseRepository.findAll();
    }

    public Mono<PurchaseDTO>getPurchaseById(Long id){
        return purchaseRepository.findById(id)
                .map(purchaseMapper::toDTO)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "La compra no existe")));
    }

    public Mono<PurchaseDTO> createPurchase(PurchaseDTO purchaseDTO) {
        return userRepository.existsById(purchaseDTO.getUserID())
                .flatMap(exists -> {
                    if (!exists) {
                        return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "El usuario no existe."));
                    }
                    Purchase purchase = purchaseMapper.toEntity(purchaseDTO);
                    return purchaseRepository.save(purchase).map(purchaseMapper::toDTO);
                });
    }

    public Mono<PurchaseDTO> updatePurchase(Long id, PurchaseDTO purchaseDTO) {
        return purchaseRepository.findById(id)
                .flatMap(existingPurchase -> {
                    purchaseMapper.updatePurchaseFromDTO(purchaseDTO, existingPurchase);
                    return purchaseRepository.save(existingPurchase).map(purchaseMapper::toDTO);
                });
    }

    public Mono<MessageResponse> deletePurchase(Long id) {
        return purchaseRepository.findById(id)
                .flatMap(purchase ->
                        purchaseRepository.delete(purchase)
                                .thenReturn(new MessageResponse("La compra fue eliminada correctamente"))
                )
                .switchIfEmpty(Mono.defer(() -> Mono.just(new MessageResponse("La compra con ID " + id + " no existe"))));
    }

}
