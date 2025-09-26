package com.litanocg.digitalcourse.entities.mappers;

import com.litanocg.digitalcourse.entities.PurchaseItem;
import com.litanocg.digitalcourse.entities.dtos.PurchaseItemDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

@Mapper
public interface PurchaseItemMapper {

    PurchaseItemMapper INSTANCE = Mappers.getMapper(PurchaseItemMapper.class);

    PurchaseItemDTO toDTO(PurchaseItem purchaseItem);

    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "statusRegistry", ignore = true)
    @Mapping(target = "statusUpdatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "purchaseItemID", ignore = true)
    PurchaseItem toEntity(PurchaseItemDTO purchaseItemDTO);

    @Mapping(target = "purchaseItemID", ignore = true)
    /*@Mapping(target = "purchaseID", ignore = true)
    @Mapping(target = "courseID", ignore = true)
    @Mapping(target = "couponID", ignore = true)
    @Mapping(target = "itemUnitPrice", ignore = true)
    @Mapping(target = "couponAmount", ignore = true)
    @Mapping(target = "discountAmount", ignore = true)*/
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "statusRegistry", ignore = true)
    @Mapping(target = "statusUpdatedAt", ignore = true)
    void updatePurchaseItemFromDTO(PurchaseItemDTO purchaseItemDTO, @MappingTarget PurchaseItem purchaseItem);
}
