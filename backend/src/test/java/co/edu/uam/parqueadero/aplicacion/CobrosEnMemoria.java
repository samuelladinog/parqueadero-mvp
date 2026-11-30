package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.cobro.Cobro;
import co.edu.uam.parqueadero.dominio.modelo.Placa;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioCobros;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Repositorio de cobros en memoria para las pruebas unitarias. */
class CobrosEnMemoria implements RepositorioCobros {

    final List<Cobro> guardados = new ArrayList<>();

    @Override
    public Optional<Cobro> buscar(Placa placa, Long sedeId, LocalDate diaOperativo) {
        return guardados.stream()
                .filter(c -> c.placa().equals(placa) && c.sedeId().equals(sedeId)
                        && c.diaOperativo().equals(diaOperativo))
                .findFirst();
    }

    @Override
    public Optional<Cobro> buscarPendienteMasReciente(Placa placa, Long sedeId) {
        return guardados.stream()
                .filter(c -> c.placa().equals(placa) && c.sedeId().equals(sedeId)
                        && c.estado().nombre().equals("PENDIENTE"))
                .max(java.util.Comparator.comparing(Cobro::diaOperativo));
    }

    @Override
    public Optional<Cobro> buscarPorId(Long id) {
        return guardados.stream().filter(c -> c.id().equals(id)).findFirst();
    }

    @Override
    public Optional<Cobro> bloquearPorId(Long id) {
        return buscarPorId(id);
    }

    @Override
    public Cobro guardar(Cobro cobro) {
        if (cobro.id() != null) {
            guardados.removeIf(c -> c.id().equals(cobro.id()));
            guardados.add(cobro);
            return cobro;
        }
        Cobro conId = cobro.conId((long) guardados.size() + 1);
        guardados.add(conId);
        return conId;
    }
}
