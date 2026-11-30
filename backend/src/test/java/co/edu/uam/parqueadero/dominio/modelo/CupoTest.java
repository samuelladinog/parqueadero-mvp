package co.edu.uam.parqueadero.dominio.modelo;

import co.edu.uam.parqueadero.dominio.excepciones.CupoNoDisponibleException;
import co.edu.uam.parqueadero.dominio.excepciones.CupoNoOcupadoException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias del cupo: solo se ocupa uno disponible y solo se libera uno ocupado. */
class CupoTest {

    @Test
    void noDebeOcuparUnCupoOcupado() {

        Cupo cupo = new Cupo(
            1L, 1L, "C01",
            TipoVehiculo.CARRO,
            EstadoCupo.OCUPADO
        );

        assertThrows(
            CupoNoDisponibleException.class,
            cupo::ocupar
        );
    }

    @Test
    void noDebeOcuparUnCupoInactivo() {

        Cupo cupo = new Cupo(
            1L, 1L, "C01",
            TipoVehiculo.CARRO,
            EstadoCupo.INACTIVO
        );

        assertThrows(
            CupoNoDisponibleException.class,
            cupo::ocupar
        );
    }

    @Test
    void noDebeLiberarUnCupoDisponible() {

        Cupo cupo = new Cupo(
            1L, 1L, "C01",
            TipoVehiculo.CARRO,
            EstadoCupo.DISPONIBLE
        );

        assertThrows(
            CupoNoOcupadoException.class,
            cupo::liberar
        );
    }
}