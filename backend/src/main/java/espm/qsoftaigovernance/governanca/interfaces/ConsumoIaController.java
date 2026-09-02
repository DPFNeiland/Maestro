package espm.qsoftaigovernance.governanca.interfaces;

import espm.qsoftaigovernance.governanca.application.ConsumoIaDetalhe;
import espm.qsoftaigovernance.governanca.application.RegistrarConsumoIaUseCase;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Adaptador local de gravação; a exposição pública depende de JWT/RBAC (ADR-005). */
@RestController
@RequestMapping("/api/v1/consumos-ia")
@Profile({"dev", "test"})
public class ConsumoIaController {

    private final RegistrarConsumoIaUseCase registrarConsumo;

    public ConsumoIaController(RegistrarConsumoIaUseCase registrarConsumo) {
        this.registrarConsumo = registrarConsumo;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ConsumoIaDetalhe> registrar(@Valid @RequestBody RegistrarConsumoIaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(registrarConsumo.registrar(request.paraComando()));
    }
}
