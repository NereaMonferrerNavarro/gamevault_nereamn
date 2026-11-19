package com.nereamn.gamevault.seguridad;

public record LoginResponseDTO(String accessToken, String tokenType, long expiresInSeconds) {}