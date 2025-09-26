package com.litanocg.digitalcourse.controllers;

import com.litanocg.digitalcourse.entities.DocumentType;
import com.litanocg.digitalcourse.entities.dtos.DocumentTypeDTO;
import com.litanocg.digitalcourse.entities.dtos.MessageResponse;
import com.litanocg.digitalcourse.services.DocumentTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Validated
@RestController
@RequestMapping({"/documenttypes"})
public class DocumentTypeController {

    @Autowired
    private DocumentTypeService documentTypeService;

    @GetMapping
    public Flux<DocumentType> getAllDocumentTypes() {
        return documentTypeService.getAllDocumentTypes();
    }

    @GetMapping("/{id}")
    public Mono<DocumentTypeDTO> getDocumentTypeById(@PathVariable Long id) {
        return documentTypeService.getDocumentTypeById(id);
    }

    @PostMapping
    public Mono<DocumentTypeDTO> createDocumentType(@Validated @RequestBody DocumentTypeDTO documentTypeDTO) {
        return documentTypeService.createDocumentType(documentTypeDTO);
    }

    @PutMapping("/{id}")
    public Mono<DocumentTypeDTO> updateDocumentType(@PathVariable Long id, @RequestBody DocumentTypeDTO documentTypeDTO) {
        return documentTypeService.updateDocumentType(id, documentTypeDTO);
    }

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<MessageResponse>> deleteDocumentType(@PathVariable Long id) {
        return documentTypeService.deleteDocumentType(id)
                .map(response -> {
                    if (response.getMessage().contains("no existe")) {
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                    }
                    return ResponseEntity.ok(response);
                });
    }

}
