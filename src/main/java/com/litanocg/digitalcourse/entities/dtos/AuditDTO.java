package com.litanocg.digitalcourse.entities.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuditDTO {

    @NotBlank(message = "El nombre de la tabla no puede estar vacío")
    @Size(min = 2, max = 100, message = "El nombre de la tabla debe tener entre 2 y 100 caracteres")
    private String tableName;

    @NotBlank(message = "La operación no puede estar vacía")
    @Size(min = 3, max = 10, message = "La operación debe ser INSERT, UPDATE o DELETE")
    private String operation;

    @NotBlank(message = "El valor de la clave no puede estar vacío")
    @Size(min = 1, max = 255, message = "El valor de la clave debe tener entre 1 y 255 caracteres")
    private String keyValue;

    private String oldValue; // Puede ser NULL si es una inserción

    private String newValue; // Puede ser NULL si es una eliminación

    @NotNull(message = "La fecha de cambio no puede estar vacía")
    private LocalDateTime changedAt;

    @NotBlank(message = "El usuario que hizo el cambio no puede estar vacío")
    @Size(min = 2, max = 100, message = "El usuario debe tener entre 2 y 100 caracteres")
    private String changedBy;

    @NotBlank(message = "El estado del registro no puede estar vacío")
    private String statusRegistry;

    private LocalDateTime statusUpdatedAt;
}
