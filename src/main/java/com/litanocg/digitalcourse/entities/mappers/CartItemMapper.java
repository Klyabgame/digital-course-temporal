package com.litanocg.digitalcourse.entities.mappers;

import com.litanocg.digitalcourse.entities.CartItem;
import com.litanocg.digitalcourse.entities.dtos.CartItemDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

@Mapper
public interface CartItemMapper {

    CartItemMapper INSTANCE = Mappers.getMapper(CartItemMapper.class);

    // Convierte de Entidad a DTO
    CartItemDTO toDTO(CartItem cartItem);

    @Mapping(target = "cartItemID", ignore = true)
    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())") // Fecha de creación automática
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())") // Fecha de actualización automática
    @Mapping(target = "statusUpdatedAt", ignore = true) // Se puede inicializar en el servicio si es necesario
    @Mapping(target = "statusRegistry", ignore = true) // Se puede inicializar en el servicio si es necesario
    CartItem toEntity(CartItemDTO cartItemDTO);

    // Actualiza la entidad desde el DTO (sin modificar `createdAt` ni `cartItemID`)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "cartItemID", ignore = true)
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "statusRegistry", ignore = true)
    @Mapping(target = "statusUpdatedAt", ignore = true)
    void updateCartItemFromDTO(CartItemDTO cartItemDTO, @MappingTarget CartItem cartItem);
}
