package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.puertos.RepositorioConsultaCobros;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Pruebas unitarias de HU-10: filtros de la consulta de cobros por placa, estado y fecha. */
class ConsultarCobrosServicioTest {

    private RepositorioConsultaCobros repositorio;
    private ConsultarCobrosServicio servicio;

    @BeforeEach
    void preparar() {
        repositorio = mock(RepositorioConsultaCobros.class);
        servicio = new ConsultarCobrosServicio(repositorio);
    }

    @Test
    void consultaSinFiltros() {
        servicio.consultar(null, null, null);
        verify(repositorio).consultar(null, null, null);
    }

    @Test
    void normalizaPlaca() {
        servicio.consultar("abc-123", null, null);
        verify(repositorio).consultar("ABC123", null, null);
    }

    @Test
    void filtraPendientes() {
        servicio.consultar(null, null, "pendiente");
        verify(repositorio).consultar(null, null, "PENDIENTE");
    }

    @Test
    void filtraPagados() {
        servicio.consultar(null, null, " pagado ");
        verify(repositorio).consultar(null, null, "PAGADO");
    }

    @Test
    void combinaFiltros() {
        LocalDate fecha = LocalDate.of(2026, 11, 29);

        servicio.consultar("abc123", fecha, "pagado");
        verify(repositorio).consultar("ABC123", fecha, "PAGADO");
    }

    @Test
    void devuelveListaVacia() {
        when(repositorio.consultar("ZZZ999", null, null))
                .thenReturn(List.of());

        assertTrue(servicio.consultar("ZZZ999", null, null).isEmpty());
    }

    @Test
    void ignoraFiltrosEnBlanco() {
        servicio.consultar(" ", null, " ");
        verify(repositorio).consultar(null, null, null);
    }
}
