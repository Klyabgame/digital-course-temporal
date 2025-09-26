package com.litanocg.digitalcourse.entities.mappers;

import com.litanocg.digitalcourse.entities.DocumentType;
import com.litanocg.digitalcourse.entities.dtos.DocumentTypeDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;
import java.time.LocalDateTime;

@Mapper
public interface DocumentTypeMapper {

    DocumentTypeMapper INSTANCE = Mappers.getMapper(DocumentTypeMapper.class);

    DocumentTypeDTO toDTO(DocumentType documentType);

    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "statusUpdatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "statusRegistry", ignore = true)
    @Mapping(target = "documentTypeID", ignore = true)
    DocumentType toEntity(DocumentTypeDTO documentTypeDTO);

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "statusUpdatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "statusRegistry", ignore = true)
    void updateDocumentTypeFromDTO(DocumentTypeDTO documentTypeDTO, @MappingTarget DocumentType documentType);
}
