package com.litanocg.digitalcourse.services;

import com.litanocg.digitalcourse.entities.DocumentType;
import com.litanocg.digitalcourse.entities.dtos.DocumentTypeDTO;
import com.litanocg.digitalcourse.entities.dtos.MessageResponse;
import com.litanocg.digitalcourse.entities.mappers.DocumentTypeMapper;
import com.litanocg.digitalcourse.repositories.DocumentTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
public class DocumentTypeService {

    @Autowired
    private DocumentTypeRepository documentTypeRepository;

    private final DocumentTypeMapper documentTypeMapper = DocumentTypeMapper.INSTANCE;

    public Flux<DocumentType> getAllDocumentTypes() {
        return documentTypeRepository.findAll();
    }

    public Mono<DocumentTypeDTO> getDocumentTypeById(Long id) {
        return documentTypeRepository.findById(id)
                .map(documentTypeMapper::toDTO)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Tipo de documento no encontrado")));
    }

    public Mono<DocumentTypeDTO> createDocumentType(DocumentTypeDTO documentTypeDTO) {
        DocumentType documentType = documentTypeMapper.toEntity(documentTypeDTO);
        return documentTypeRepository.save(documentType).map(documentTypeMapper::toDTO);
    }

    public Mono<DocumentTypeDTO> updateDocumentType(Long id, DocumentTypeDTO documentTypeDTO) {
        return documentTypeRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "El tipo de documento con ID " + id + " no existe")))
                .flatMap(existingDocumentType -> {
                    existingDocumentType.setDocumentTypeCode(documentTypeDTO.getDocumentTypeCode());
                    existingDocumentType.setDocumentTypeDescription(documentTypeDTO.getDocumentTypeDescription());
                    existingDocumentType.setUpdatedAt(LocalDateTime.now()); // Actualiza la fecha de modificación

                    return documentTypeRepository.save(existingDocumentType)
                            .map(updatedDocumentType -> {
                                DocumentTypeDTO dto = documentTypeMapper.toDTO(updatedDocumentType);
                                dto.setDocumentTypeID(updatedDocumentType.getDocumentTypeID()); // Incluir ID en la respuesta
                                return dto;
                            });
                });
    }

    public Mono<MessageResponse> deleteDocumentType(Long id) {
        return documentTypeRepository.findById(id)
                .flatMap(documentType ->
                        documentTypeRepository.delete(documentType)
                                .thenReturn(new MessageResponse("El tipo de documento fue eliminado correctamente"))
                )
                .switchIfEmpty(Mono.defer(() -> Mono.just(new MessageResponse("El tipo de documento con ID " + id + " no existe"))));
    }

}
