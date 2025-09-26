package com.litanocg.digitalcourse.entities.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartDTO {

    //@NotNull(message = "El ID del carrito no puede estar vacío")
    private Long cartID;

    @NotNull(message = "El ID del usuario no puede estar vacío")
    private Long userID;

    @NotBlank(message = "El estado del carrito no puede estar vacío")
    private String cartStatus;

    //private List<CartItemDTO> cartItems = new ArrayList<>(); // Evita que sea null
    //private BigDecimal totalPrice = BigDecimal.ZERO; // Evita que sea null
}
