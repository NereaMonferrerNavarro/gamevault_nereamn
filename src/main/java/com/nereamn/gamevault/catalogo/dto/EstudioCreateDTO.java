package com.nereamn.gamevault.catalogo.dto;

import jakarta.validation.constraints.NotBlank;

public record EstudioCreateDTO(
        @NotBlank(message = "El nombre del estudio no debe estar vacío") String nombre,
        @NotBlank(message = "El país del estudio no debe estar vacío") String pais
) {
}
