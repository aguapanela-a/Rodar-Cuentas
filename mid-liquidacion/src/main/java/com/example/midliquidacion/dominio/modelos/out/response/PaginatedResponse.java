package com.example.midliquidacion.dominio.modelos.out.response;

import java.util.List;

public record PaginatedResponse<T>(
    List<T> content,
    Integer totalElements,
    Integer totalPages
) {}