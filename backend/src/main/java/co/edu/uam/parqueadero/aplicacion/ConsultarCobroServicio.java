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

    /**
     * Cobro que la caja debe atender: la deuda PENDIENTE más reciente de la placa, de cualquier día (un carro que
     * pasó la noche), o si no debe nada, el cobro del día. Es el mismo criterio con el que la barrera decide (RN-06),
     * así la caja nunca dice "puede salir" a un vehículo que la barrera va a detener.
     *
     * @param sedeId identificador de la sede
     * @param placa placa tal como la escribe el operador; se normaliza
     * @return el cobro por atender, o vacío si no tiene deudas ni cobro hoy
     */
    public Optional<Cobro> paraCaja(Long sedeId, String placa) {
        Placa normalizada = Placa.de(placa);
        return cobros.buscarPendienteMasReciente(normalizada, sedeId)
                .or(() -> cobros.buscar(normalizada, sedeId, DiaOperativo.de(LocalDateTime.now(reloj))));
    }
}
