package com.nereamn.gamevault.catalogo.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public record VideojuegoCreateDTO(
        @NotBlank(message = "El título no debe estar vacío") @Size(max= 150, message = "El tamaño máximo es 150 caracteres") String titulo,
        @NotNull(message = "El precio no debe estar vacío") @PositiveOrZero(message = "El precio debe ser positivo o 0") BigDecimal precio,
        @NotNull(message = "La fecha de lanzamiento no debe estar vacía") @PastOrPresent(message = "Debe ser una fecha actual o pasada") LocalDate fechaLanzamiento,
        @NotNull(message = "El id del estudio no debe estar vacío") Long estudioId,
        Map<String, Object> detallesPlataforma
) { }


