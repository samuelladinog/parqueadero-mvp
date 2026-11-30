package co.edu.uam.parqueadero.dominio.puertos;

import co.edu.uam.parqueadero.dominio.cobro.Pago;

import java.util.Optional;

/** Puerto de persistencia de los pagos (HU-08). */
public interface RepositorioPagos {

    /**
     * {@return el pago hecho con esa clave, o vacío}
     *
     * @param claveIdempotencia clave de la solicitud de pago
     */
    Optional<Pago> buscarPorClave(String claveIdempotencia);

    /**
     * {@return el pago del cobro, o vacío si no se ha pagado}
     *
     * @param cobroId cobro
     */
    Optional<Pago> buscarPorCobro(Long cobroId);

    /**
     * {@return el pago guardado, con su id}
     *
     * @param pago pago a guardar
     */
    Pago guardar(Pago pago);
}
