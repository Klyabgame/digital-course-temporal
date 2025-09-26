package com.litanocg.digitalcourse.entities.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class CartItemDTO {

    @NotNull(message = "El ID del carrito no puede estar vacío")
    private Long cartID;

    @NotNull(message = "El ID del curso no puede estar vacío")
    private Long courseID;

    @NotNull(message = "La cantidad del ítem no puede estar vacía")
    @Min(value = 1, message = "La cantidad del ítem debe ser al menos 1")
    private Integer itemQuantity;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY) // Solo lectura
    private BigDecimal itemUnitPrice;

}
