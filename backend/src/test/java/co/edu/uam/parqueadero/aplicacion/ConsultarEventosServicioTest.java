package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.puertos.RepositorioConsultaEventos;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Pruebas unitarias de HU-10: filtros de la consulta de eventos por placa y fecha. */
class ConsultarEventosServicioTest {

    private RepositorioConsultaEventos repositorio;
    private ConsultarEventosServicio servicio;

    @BeforeEach
    void preparar() {
        repositorio = mock(RepositorioConsultaEventos.class);
        servicio = new ConsultarEventosServicio(repositorio);
    }

    @Test
    void consultaSinFiltros() {
        servicio.consultar(null, null);
        verify(repositorio).consultar(null, null);
    }

    @Test
    void normalizaLaPlaca() {
        servicio.consultar("abc-123", null);
        verify(repositorio).consultar("ABC123", null);
    }

    @Test
    void filtraPorFecha() {
        LocalDate fecha = LocalDate.of(2026, 11, 29);
        servicio.consultar(null, fecha);
        verify(repositorio).consultar(null, fecha);
    }

    @Test
    void combinaPlacaYFecha() {
        LocalDate fecha = LocalDate.of(2026, 11, 29);
        servicio.consultar("abc 123", fecha);
        verify(repositorio).consultar("ABC123", fecha);
    }

    @Test
    void devuelveListaVaciaCuandoNoHayRegistros() {
        when(repositorio.consultar("ZZZ999", null))
                .thenReturn(List.of());

        assertTrue(servicio.consultar("ZZZ999", null).isEmpty());
    }

    @Test
    void ignoraPlacaEnBlanco() {
        servicio.consultar("   ", null);
        verify(repositorio).consultar(null, null);
    }
}
