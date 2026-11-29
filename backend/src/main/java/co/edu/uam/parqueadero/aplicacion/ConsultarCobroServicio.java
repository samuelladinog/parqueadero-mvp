package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.cobro.Cobro;
import co.edu.uam.parqueadero.dominio.cobro.DiaOperativo;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioCobros;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Consulta el cobro de una placa en el día operativo actual. Lo usan la caja (HU-08) y la salida (HU-09).
 */
public class ConsultarCobroServicio {

    private final RepositorioCobros cobros;
    private final Clock reloj;

    public ConsultarCobroServicio(RepositorioCobros cobros, Clock reloj) {
        this.cobros = cobros;
        this.reloj = reloj;
    }

    public Optional<Cobro> delDia(Long sedeId, String placa) {
        return cobros.buscar(Placa.de(placa), sedeId, DiaOperativo.de(LocalDateTime.now(reloj)));
    }
}
