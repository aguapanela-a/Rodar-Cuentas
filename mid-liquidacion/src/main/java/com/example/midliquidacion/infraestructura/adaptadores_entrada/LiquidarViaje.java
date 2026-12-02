package com.example.midliquidacion.infraestructura.adaptadores_entrada;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.LiquidarViajeIn;
import com.example.midliquidacion.dominio.modelos.in.response.LiquidacionResponse;


//Controller para liquidaciones, tiene el metodo post para liquidar

@RestController
@RequestMapping("/liquidaciones")
public class LiquidarViaje {
    private final LiquidarViajeIn liquidarViajeIn;

    public LiquidarViaje(LiquidarViajeIn liquidarViajeIn) {
        this.liquidarViajeIn = liquidarViajeIn;
    }

    
    @PostMapping
    public ResponseEntity<LiquidacionResponse> liquidar(
            @RequestBody LiquidarViajePeticion peticion) {
        return ResponseEntity.ok(liquidarViajeIn.liquidarViaje(peticion.viajeId()));
    }

    public record LiquidarViajePeticion(
            String viajeId
    ){}

}
