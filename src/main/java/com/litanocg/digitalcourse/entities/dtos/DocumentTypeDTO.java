package com.litanocg.digitalcourse.entities.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DocumentTypeDTO {

    private Long documentTypeID;

    @NotBlank(message = "El código del tipo de documento no puede estar vacío")
    @Size(min = 1, max = 10, message = "El código debe tener entre 1 y 10 caracteres")
    private String documentTypeCode;

    @NotBlank(message = "La descripción del tipo de documento no puede estar vacía")
    @Size(min = 2, max = 255, message = "La descripción debe tener entre 2 y 255 caracteres")
    private String documentTypeDescription;

}
