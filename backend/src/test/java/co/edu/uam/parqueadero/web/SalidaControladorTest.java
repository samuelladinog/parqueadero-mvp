package co.edu.uam.parqueadero.web;

import co.edu.uam.parqueadero.aplicacion.RegistrarSalidaServicio;
import co.edu.uam.parqueadero.dominio.cobro.DecisionBarrera;
import co.edu.uam.parqueadero.dominio.modelo.EventoAcceso;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import co.edu.uam.parqueadero.dominio.modelo.TipoEvento;
import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Pruebas del controlador de salidas: la respuesta trae siempre si la barrera abre y por qué. */
@WebMvcTest(SalidaControlador.class)
@WithMockUser
class SalidaControladorTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private RegistrarSalidaServicio registrarSalida;

    @Test
    void conPagoLaBarreraAbreYDevuelveElEvento() throws Exception {
        var evento = new EventoAcceso(9L, 1L, Placa.de("ABC123"), TipoVehiculo.CARRO, TipoEvento.SALIDA, 95.0, false,
                null, LocalDateTime.of(2026, 11, 26, 14, 0), 7L);
        when(registrarSalida.registrar(eq(1L), any())).thenReturn(new RegistrarSalidaServicio.Resultado(
                new DecisionBarrera(true, "ABRE: pago registrado"), Placa.de("ABC123"), Optional.of(evento)));

        mvc.perform(post("/api/sedes/1/salidas/camara").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"plate\": \"ABC123\", \"score\": 0.95}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.abre").value(true))
                .andExpect(jsonPath("$.motivo").value("ABRE: pago registrado"))
                .andExpect(jsonPath("$.evento.tipo").value("SALIDA"));
    }

    @Test
    void conCobroPendienteNoAbreYExplicaElMotivo() throws Exception {
        when(registrarSalida.registrar(eq(1L), any())).thenReturn(new RegistrarSalidaServicio.Resultado(
                new DecisionBarrera(false, "NO ABRE: tiene un cobro pendiente de $ 10.000"), Placa.de("ABC123"),
                Optional.empty()));

        mvc.perform(post("/api/sedes/1/salidas/manual").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"placa\": \"ABC123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.abre").value(false))
                .andExpect(jsonPath("$.motivo").value("NO ABRE: tiene un cobro pendiente de $ 10.000"))
                .andExpect(jsonPath("$.evento").doesNotExist());
    }
}
