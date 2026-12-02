package com.example.midliquidacion.dominio.modelos.out.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class HistorialMovimientosResponse {

    private String cedula;
    private Integer pagina;
    private Integer tamano;
    private Integer total;
    private List<MovimientoResponse> datos;
}