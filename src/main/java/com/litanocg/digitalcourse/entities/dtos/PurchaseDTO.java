package com.litanocg.digitalcourse.entities.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class PurchaseDTO {

    @NotNull(message = "El ID del usuario no puede estar vacío")
    private Long userID;

    @NotNull(message = "El monto total de la compra no puede estar vacío")
    @DecimalMin(value = "0.0", inclusive = false, message = "El monto total debe ser mayor a 0")
    private BigDecimal totalPurchaseAmount;

    @DecimalMin(value = "0.0", message = "El descuento no puede ser negativo")
    private BigDecimal discountTotal;

    @NotBlank(message = "El método de pago no puede estar vacío")
    @Size(max = 50, message = "El método de pago no puede tener más de 50 caracteres")
    private String paymentMethod;

    @Size(max = 10, message = "La moneda no puede tener más de 10 caracteres")
    private String currency;

}
