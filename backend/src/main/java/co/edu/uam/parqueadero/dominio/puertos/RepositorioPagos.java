package co.edu.uam.parqueadero.dominio.puertos;

import co.edu.uam.parqueadero.dominio.cobro.Pago;

import java.util.Optional;

public interface RepositorioPagos {

    Optional<Pago> buscarPorClave(String claveIdempotencia);

    Optional<Pago> buscarPorCobro(Long cobroId);

    Pago guardar(Pago pago);
}
