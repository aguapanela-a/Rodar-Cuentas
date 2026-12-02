package com.example.midliquidacion.infraestructura.adaptadores_entrada;

import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.LiquidarViajeIn;
import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.RecargarSaldoIn;
import com.example.midliquidacion.aplicacion.puertos.puertos_entrada.TotalViajesCuentasIn;
import com.example.midliquidacion.dominio.modelos.in.response.LiquidacionResponse;
import com.example.midliquidacion.dominio.modelos.in.response.TotalViajesMesResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AdaptadoresEntradaTest {

    private final LiquidarViajeIn liquidaciones = mock(LiquidarViajeIn.class);
    private final RecargarSaldoIn recargas = mock(RecargarSaldoIn.class);
    private final TotalViajesCuentasIn totales = mock(TotalViajesCuentasIn.class);
    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.standaloneSetup(
                new LiquidarViaje(liquidaciones),
                new RecargarSaldo(recargas),
                new TotalViajeCuentas(totales)
        ).build();
    }

    @Test
    void postLiquidacionesDelegaElViajeYRetornaElResultado() throws Exception {
        when(liquidaciones.liquidarViaje("v1")).thenReturn(
                new LiquidacionResponse(
                        "v1",
                        new BigDecimal("3500"),
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        new BigDecimal("3500"),
                        new BigDecimal("1500")
                )
        );

        mvc.perform(post("/liquidaciones")
                        .contentType("application/json")
                        .content("{\"viajeId\":\"v1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.viajeId").value("v1"))
                .andExpect(jsonPath("$.total").value(3500));

        verify(liquidaciones).liquidarViaje("v1");
    }

    @Test
    void postRecargasDelegaCedulaYValor() throws Exception {
        when(recargas.recargarSaldo("123", new BigDecimal("2000"))).thenReturn(
                "https://checkout.example/session"
        );

        mvc.perform(post("/recargar-saldo/123")
                        .contentType("application/json")
                        .content("{\"valor\":2000}"))
                .andExpect(status().isOk())
                .andExpect(content().string("https://checkout.example/session"));

        verify(recargas).recargarSaldo("123", new BigDecimal("2000"));
    }

    @Test
    void getResumenValidaMesYDelegaLosParametros() throws Exception {
        when(totales.consultarTotalViajesMes("123", java.time.YearMonth.of(2026, 2)))
                .thenReturn(new TotalViajesMesResponse(2, new BigDecimal("30"),
                        new BigDecimal("5000"), null));

        mvc.perform(get("/usuarios/123/resumen-gasto").param("mes", "2026-02"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cantidadViajes").value(2))
                .andExpect(jsonPath("$.minutosTotales").value(30));

        verify(totales).consultarTotalViajesMes("123", java.time.YearMonth.of(2026, 2));
    }
}
