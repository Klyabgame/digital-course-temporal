package com.litanocg.digitalcourse.entities.mappers;

import com.litanocg.digitalcourse.entities.Purchase;
import com.litanocg.digitalcourse.entities.dtos.PurchaseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

@Mapper
public interface PurchaseMapper {

    PurchaseMapper INSTANCE = Mappers.getMapper(PurchaseMapper.class);

    PurchaseDTO toDTO(Purchase purchase);

    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "statusRegistry", ignore = true)
    @Mapping(target = "statusUpdatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "purchaseID", ignore = true)
    Purchase toEntity(PurchaseDTO purchaseDTO);


    @Mapping(target = "purchaseID", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "statusRegistry", ignore = true)
    @Mapping(target = "statusUpdatedAt", ignore = true)
    void updatePurchaseFromDTO(PurchaseDTO purchaseDTO, @MappingTarget Purchase purchase);

}
