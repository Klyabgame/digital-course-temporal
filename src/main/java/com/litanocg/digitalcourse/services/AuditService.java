package com.litanocg.digitalcourse.services;

import com.litanocg.digitalcourse.entities.Audit;
import com.litanocg.digitalcourse.entities.dtos.AuditDTO;
import com.litanocg.digitalcourse.entities.dtos.MessageResponse;
import com.litanocg.digitalcourse.entities.mappers.AuditMapper;
import com.litanocg.digitalcourse.repositories.AuditRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
public class AuditService {

    @Autowired
    private AuditRepository auditRepository;

    private final AuditMapper auditMapper = AuditMapper.INSTANCE;

    // Obtener todos los registros de auditoría
    public Flux<Audit> getAllAudits() {
        return auditRepository.findAll();
    }

    // Obtener un registro de auditoría por ID
    public Mono<AuditDTO> getAuditById(Long id) {
        return auditRepository.findById(id)
                .map(auditMapper::toDTO)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro de auditoría no encontrado")));
    }

    // Crear un nuevo registro de auditoría
    public Mono<AuditDTO> createAudit(AuditDTO auditDTO) {
        Audit audit = auditMapper.toEntity(auditDTO);
        audit.setChangedAt(LocalDateTime.now()); // Se asigna la fecha actual
        audit.setStatusUpdatedAt(LocalDateTime.now());

        return auditRepository.save(audit).map(auditMapper::toDTO);
    }

    // Actualizar un registro de auditoría
    public Mono<AuditDTO> updateAudit(Long id, AuditDTO auditDTO) {
        return auditRepository.findById(id)
                .flatMap(existingAudit -> {
                    auditMapper.updateAuditFromDTO(auditDTO, existingAudit);
                    existingAudit.setStatusUpdatedAt(LocalDateTime.now()); // Solo se actualiza `statusUpdatedAt`
                    return auditRepository.save(existingAudit);
                })
                .map(auditMapper::toDTO)
                .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "Registro de auditoría no encontrado")));
    }

    // Eliminar un registro de auditoría
    public Mono<MessageResponse> deleteAudit(Long id) {
        return auditRepository.findById(id)
                .flatMap(audit ->
                        auditRepository.delete(audit)
                                .thenReturn(new MessageResponse("El registro de auditoría fue eliminado correctamente"))
                )
                .switchIfEmpty(Mono.defer(() -> Mono.just(new MessageResponse("El registro de auditoría con ID " + id + " no existe"))));
    }
}
