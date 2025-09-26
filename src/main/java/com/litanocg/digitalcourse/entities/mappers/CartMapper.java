package com.litanocg.digitalcourse.entities.mappers;

import com.litanocg.digitalcourse.entities.Cart;
import com.litanocg.digitalcourse.entities.dtos.CartDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

import java.lang.annotation.Target;

@Mapper
public interface CartMapper {

    CartMapper INSTANCE = Mappers.getMapper(CartMapper.class);

    @Mapping(target = "cartID", source = "cartID")  // Asegura que se mapea bien
    CartDTO toDTO (Cart cart);

    @Mapping(target = "createdAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "statusUpdatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "statusRegistry", ignore = true) // Se puede inicializar en el servicio si es necesario
    @Mapping(target = "cartID", ignore = true) // Se ignora porque es autogenerado en la BD
    Cart toEntity(CartDTO cartDTO);

    @Mapping(target = "cartID", ignore = true)  // Ignorar al convertir DTO → Entity
    @Mapping(target = "createdAt", ignore = true) // No modificar createdAt
    @Mapping(target = "updatedAt", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "statusRegistry", ignore = true)
    @Mapping(target = "statusUpdatedAt", ignore = true)
    void updateCartFromDTO(CartDTO cartDTO, @MappingTarget Cart cart);

}
