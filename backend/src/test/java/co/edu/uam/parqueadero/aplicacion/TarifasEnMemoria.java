package co.edu.uam.parqueadero.aplicacion;

import co.edu.uam.parqueadero.dominio.modelo.FranjaTarifaria;
import co.edu.uam.parqueadero.dominio.modelo.Tarifa;
import co.edu.uam.parqueadero.dominio.modelo.TipoVehiculo;
import co.edu.uam.parqueadero.dominio.puertos.RepositorioTarifas;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Repositorio de tarifas en memoria para las pruebas unitarias. */
class TarifasEnMemoria implements RepositorioTarifas {

    static final long CARRO_DIURNA = 1L;
    static final long CARRO_NOCTURNA = 2L;

    private final List<Tarifa> tarifas = new ArrayList<>();

    /** Las mismas tarifas de la V2: carro $10.000 / $8.000 y moto $0. */
    static TarifasEnMemoria deDemo(Long sedeId) {
        var repo = new TarifasEnMemoria();
        LocalTime seis = LocalTime.of(6, 0);
        LocalTime dieciocho = LocalTime.of(18, 0);
        repo.tarifas.add(new Tarifa(CARRO_DIURNA, sedeId, TipoVehiculo.CARRO, FranjaTarifaria.DIURNA,
                "Carro diurna", seis, dieciocho, new BigDecimal("10000.00"), true));
        repo.tarifas.add(new Tarifa(CARRO_NOCTURNA, sedeId, TipoVehiculo.CARRO, FranjaTarifaria.NOCTURNA,
                "Carro nocturna", dieciocho, seis, new BigDecimal("8000.00"), true));
        repo.tarifas.add(new Tarifa(3L, sedeId, TipoVehiculo.MOTO, FranjaTarifaria.DIURNA,
                "Moto diurna", seis, dieciocho, BigDecimal.ZERO, true));
        repo.tarifas.add(new Tarifa(4L, sedeId, TipoVehiculo.MOTO, FranjaTarifaria.NOCTURNA,
                "Moto nocturna", dieciocho, seis, BigDecimal.ZERO, true));
        return repo;
    }

    @Override
    public Optional<Tarifa> buscarPorHora(Long sedeId, TipoVehiculo tipo, LocalTime hora) {
        return tarifas.stream()
                .filter(t -> t.sedeId().equals(sedeId) && t.tipoVehiculo() == tipo && t.activa() && t.aplicaEn(hora))
                .findFirst();
    }

    @Override
    public Optional<Tarifa> buscarActiva(Long sedeId, TipoVehiculo tipo, FranjaTarifaria franja) {
        return tarifas.stream()
                .filter(t -> t.sedeId().equals(sedeId) && t.tipoVehiculo() == tipo && t.franja() == franja)
                .findFirst();
    }

    @Override
    public List<Tarifa> listarPorSede(Long sedeId) {
        return tarifas.stream().filter(t -> t.sedeId().equals(sedeId)).toList();
    }

    @Override
    public Tarifa guardar(Tarifa tarifa) {
        tarifas.add(tarifa);
        return tarifa;
    }
}
