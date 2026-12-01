package com.example.midliquidacion.infraestructura.adaptadores_entrada;

import java.time.OffsetDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.TotalViajesCuentasIn;
import com.example.midliquidacion.dominio.modelos.in.response.TotalViajesMesResponse;



//Controller para liquidaciones, tiene el metodo post para liquidar

@RestController
@RequestMapping("/liquidaciones")
public class TotalViajeCuentas {
    @Autowired
    private TotalViajesCuentasIn totalViajeCuentasIn;

    
    @GetMapping
    public ResponseEntity<TotalViajesMesResponse> l(
            @RequestBody ViajeCuentasTotalPeticion peticion) {
        return ResponseEntity.ok(totalViajeCuentasIn.consultarTotalViajesMes(peticion.viajeId(), peticion.anioMes()));
    }

    public record ViajeCuentasTotalPeticion(
            String viajeId,
            OffsetDateTime anioMes
    ){}

}
