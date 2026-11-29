package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.modelo.Cupo;
import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioCupos;
import co.edu.uam.parqueadero.dominio.excepciones.ParqueaderoLlenoException;
import co.edu.uam.parqueadero.dominio.excepciones.CupoNoEncontradoException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
public class ControlCupos {

    private final RepositorioCupos repositorioCupos;

    public ControlCupos(RepositorioCupos repositorioCupos) {
        this.repositorioCupos = Objects.requireNonNull(repositorioCupos);
    }

    @Transactional(readOnly = true)
    public long consultarDisponibilidad(
            Long sedeId, TipoVehiculo tipoVehiculo) {

        return repositorioCupos.contarDisponibles(
            sedeId, tipoVehiculo
        );
    }

    @Transactional(readOnly = true)
    public boolean hayDisponibilidad(
            Long sedeId, TipoVehiculo tipoVehiculo) {

        return consultarDisponibilidad(
            sedeId, tipoVehiculo
        ) > 0;
    }

    @Transactional
    public Cupo asignarCupo(
            Long sedeId, TipoVehiculo tipoVehiculo) {

        Cupo cupo = repositorioCupos
            .buscarDisponible(sedeId, tipoVehiculo)
            .orElseThrow(() ->
                new ParqueaderoLlenoException(tipoVehiculo)
            );

        cupo.ocupar();

        return repositorioCupos.guardar(cupo);
    }

    @Transactional
    public Cupo liberarCupo(Long cupoId) {

        Cupo cupo = repositorioCupos
            .buscarPorId(cupoId)
            .orElseThrow(() ->
                new CupoNoEncontradoException(cupoId)
            );

        cupo.liberar();

        return repositorioCupos.guardar(cupo);
    }
}
