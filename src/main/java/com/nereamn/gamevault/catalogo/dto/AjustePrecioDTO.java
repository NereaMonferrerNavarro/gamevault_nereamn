package com.nereamn.gamevault.catalogo.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AjustePrecioDTO
    (@NotNull @Digits(integer = 8,fraction = 2) BigDecimal porcentaje){
}
