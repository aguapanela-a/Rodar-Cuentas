package com.example.midliquidacion.dominio.modelos.out.response;


import java.time.OffsetDateTime;
//Solo tiene los datos necesarios del API

public record ViajesResponse(
    String usuarioId,
    String zonaDestinoId,
    String estado,
    OffsetDateTime inicioEn,
    OffsetDateTime finEn
) {}