package com.litanocg.digitalcourse.entities.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PurchaseItemDTO {

    @NotNull(message = "El ID de la compra no puede estar vacío")
    private Long purchaseID;

    @NotNull(message = "El ID del curso no puede estar vacío")
    private Long courseID;

    private Long couponID;

    @NotNull(message = "La cantidad del ítem no puede estar vacía")
    private Integer itemQuantity;

    @NotNull(message = "El precio unitario no puede estar vacío")
    @DecimalMin(value = "0.0", inclusive = false, message = "El precio unitario debe ser mayor a 0")
    private BigDecimal itemUnitPrice;

    private BigDecimal couponAmount;

    private BigDecimal discountAmount;

}
