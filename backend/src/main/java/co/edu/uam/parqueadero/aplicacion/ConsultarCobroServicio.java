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

    /**
     * Crea el servicio de consulta.
     *
     * @param cobros puerto de cobros
     * @param reloj reloj para calcular el día operativo actual
     */
    public ConsultarCobroServicio(RepositorioCobros cobros, Clock reloj) {
        this.cobros = cobros;
        this.reloj = reloj;
    }

    /**
     * Busca el cobro del día operativo actual de una placa (lo usa la caja).
     *
     * @param sedeId identificador de la sede
     * @param placa placa tal como la escribe el operador; se normaliza
     * @return el cobro del día, o vacío si la placa no tiene cobro hoy
     */
    public Optional<Cobro> delDia(Long sedeId, String placa) {
        return cobros.buscar(Placa.de(placa), sedeId, DiaOperativo.de(LocalDateTime.now(reloj)));
    }
}
