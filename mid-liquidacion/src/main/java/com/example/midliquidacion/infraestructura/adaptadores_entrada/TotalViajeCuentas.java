package com.example.midliquidacion.infraestructura.adaptadores_entrada;

import java.time.YearMonth;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.TotalViajesCuentasIn;
import com.example.midliquidacion.dominio.modelos.in.response.TotalViajesMesResponse;



//Controller para usuarios, tiene el metodo post para tener resumen mensual


@RestController
@RequestMapping("/usuarios")
public class TotalViajeCuentas {

    private final TotalViajesCuentasIn totalViajeCuentasIn;

    public TotalViajeCuentas(TotalViajesCuentasIn totalViajeCuentasIn) {
        this.totalViajeCuentasIn = totalViajeCuentasIn;
    }

    @GetMapping("/{id}/resumen-gasto")
    public ResponseEntity<TotalViajesMesResponse> consultarTotalViajesMes(
            @PathVariable String id,
            @RequestParam YearMonth mes) {

        return ResponseEntity.ok(
            totalViajeCuentasIn.consultarTotalViajesMes(id, mes)
        );
    }
}
