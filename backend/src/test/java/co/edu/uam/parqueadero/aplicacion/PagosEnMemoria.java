package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.cobro.Pago;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioPagos;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Repositorio de pagos en memoria para las pruebas unitarias. */
class PagosEnMemoria implements RepositorioPagos {

    final List<Pago> guardados = new ArrayList<>();

    @Override
    public Optional<Pago> buscarPorClave(String claveIdempotencia) {
        return guardados.stream().filter(p -> p.claveIdempotencia().equals(claveIdempotencia)).findFirst();
    }

    @Override
    public Optional<Pago> buscarPorCobro(Long cobroId) {
        return guardados.stream().filter(p -> p.cobroId().equals(cobroId)).findFirst();
    }

    @Override
    public Pago guardar(Pago pago) {
        Pago conId = pago.conId((long) guardados.size() + 1);
        guardados.add(conId);
        return conId;
    }
}
