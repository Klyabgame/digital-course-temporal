package com.litanocg.digitalcourse.entities.mappers;

import com.litanocg.digitalcourse.entities.Audit;
import com.litanocg.digitalcourse.entities.dtos.AuditDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

@Mapper
public interface AuditMapper {

    AuditMapper INSTANCE = Mappers.getMapper(AuditMapper.class);

    AuditDTO toDTO(Audit audit);

    @Mapping(target = "changedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "statusUpdatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "auditID", ignore = true) // Se ignora porque es autogenerado
    Audit toEntity(AuditDTO auditDTO);

    @Mapping(target = "auditID", ignore = true)
    @Mapping(target = "changedAt", ignore = true) // No modificar la fecha del cambio original
    void updateAuditFromDTO(AuditDTO auditDTO, @MappingTarget Audit audit);
}
