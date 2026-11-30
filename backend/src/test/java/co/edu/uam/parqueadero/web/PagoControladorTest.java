package co.edu.uam.parqueadero.web;

import co.edu.uam.parqueadero.aplicacion.RegistrarPagoServicio;
import co.edu.uam.parqueadero.dominio.cobro.MedioPago;
import co.edu.uam.parqueadero.dominio.cobro.Pago;
import co.edu.uam.parqueadero.dominio.excepciones.ClaveIdempotenciaEnUsoException;
import co.edu.uam.parqueadero.dominio.excepciones.CobroNoEncontradoException;
import co.edu.uam.parqueadero.dominio.excepciones.TransicionCobroInvalidaException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Pruebas del controlador de pagos: 201 al pagar, 200 si ya estaba pagado y errores 404, 409 y 422. */
@WebMvcTest(PagoControlador.class)
@WithMockUser
class PagoControladorTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private RegistrarPagoServicio registrarPago;

    private static final Pago PAGO = new Pago(1L, 7L, new BigDecimal("10000"), MedioPago.EFECTIVO, "caja-1",
            LocalDateTime.of(2026, 11, 26, 11, 0), LocalDateTime.of(2026, 11, 27, 5, 59, 59));

    @Test
    void elPrimerPagoResponde201() throws Exception {
        when(registrarPago.pagarEnEfectivo(eq(1L), eq(7L), eq("caja-1")))
                .thenReturn(new RegistrarPagoServicio.Resultado(PAGO, true));

        mvc.perform(post("/api/sedes/1/cobros/7/pago").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"claveIdempotencia\": \"caja-1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.yaPagado").value(false))
                .andExpect(jsonPath("$.paseValidoHasta").value("2026-11-27T05:59:59"));
    }

    @Test
    void unCobroYaPagadoResponde200SinDuplicar() throws Exception {
        when(registrarPago.pagarEnEfectivo(eq(1L), eq(7L), any()))
                .thenReturn(new RegistrarPagoServicio.Resultado(PAGO, false));

        mvc.perform(post("/api/sedes/1/cobros/7/pago").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.yaPagado").value(true))
                .andExpect(jsonPath("$.mensaje").value("El cobro ya estaba pagado; no se registró un pago nuevo"));
    }

    @Test
    void unCobroInexistenteResponde404() throws Exception {
        when(registrarPago.pagarEnEfectivo(eq(1L), eq(99L), any())).thenThrow(new CobroNoEncontradoException(99L));

        mvc.perform(post("/api/sedes/1/cobros/99/pago").with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void unCobroAnuladoResponde422() throws Exception {
        when(registrarPago.pagarEnEfectivo(eq(1L), eq(7L), any()))
                .thenThrow(new TransicionCobroInvalidaException("ANULADO", "pagar"));

        mvc.perform(post("/api/sedes/1/cobros/7/pago").with(csrf()))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("No se puede pagar un cobro en estado ANULADO"));
    }

    @Test
    void unaClaveUsadaEnOtroCobroResponde409() throws Exception {
        when(registrarPago.pagarEnEfectivo(eq(1L), eq(8L), any()))
                .thenThrow(new ClaveIdempotenciaEnUsoException("caja-1-0001", 7L));

        mvc.perform(post("/api/sedes/1/cobros/8/pago").with(csrf())
                        .contentType("application/json").content("{\"claveIdempotencia\": \"caja-1-0001\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Clave de idempotencia en uso"));
    }
}
