package com.example.midliquidacion.dominio.modelos.out.response;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class BilleteraResponse {

    private String cedula;
    private BigDecimal saldo;
    private String moneda;
}