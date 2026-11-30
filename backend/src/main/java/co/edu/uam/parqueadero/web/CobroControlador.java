package co.edu.uam.parqueadero.web;

import co.edu.uam.parqueadero.aplicacion.ConsultarCobroServicio;
import co.edu.uam.parqueadero.dominio.cobro.Cobro;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Cobro del día operativo de una placa (F-03). 204 si la placa no tiene cobro hoy (por ejemplo, una moto a $0).
 */
@RestController
@RequestMapping("/api/sedes/{sedeId}/cobros")
public class CobroControlador {

    private final ConsultarCobroServicio consultarCobro;

    public CobroControlador(ConsultarCobroServicio consultarCobro) {
        this.consultarCobro = consultarCobro;
    }

    @GetMapping("/hoy")
    public ResponseEntity<CobroRespuesta> delDia(@PathVariable Long sedeId, @RequestParam String placa) {
        return consultarCobro.delDia(sedeId, placa)
                .map(cobro -> ResponseEntity.ok(CobroRespuesta.desde(cobro)))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /**
     * Cobro que atiende la caja: la deuda pendiente más reciente (de cualquier día) o, si no hay, el cobro de hoy.
     *
     * @param sedeId sede
     * @param placa placa
     * @return 200 con el cobro, o 204 si la placa no debe nada ni tiene cobro hoy
     */
    @GetMapping("/caja")
    public ResponseEntity<CobroRespuesta> paraCaja(@PathVariable Long sedeId, @RequestParam String placa) {
        return consultarCobro.paraCaja(sedeId, placa)
                .map(cobro -> ResponseEntity.ok(CobroRespuesta.desde(cobro)))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    public record CobroRespuesta(Long id, String placa, Long sedeId, Long tarifaId, LocalDate diaOperativo,
                                 BigDecimal valor, String estado, boolean permiteSalida,
                                 LocalDateTime fechaCreacion) {

        static CobroRespuesta desde(Cobro cobro) {
            return new CobroRespuesta(cobro.id(), cobro.placa().valor(), cobro.sedeId(), cobro.tarifaId(),
                    cobro.diaOperativo(), cobro.valor(), cobro.estado().nombre(), cobro.permiteSalida(),
                    cobro.fechaCreacion());
        }
    }
}
