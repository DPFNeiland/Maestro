package espm.qsoftaigovernance.governanca.interfaces;

import espm.qsoftaigovernance.governanca.application.ConsultarConsumoEquipeUseCase;
import espm.qsoftaigovernance.governanca.application.PaginaConsumoIa;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@Validated
@RequestMapping("/api/v1/empresas/{empresaId}/departamentos/{departamentoId}"
        + "/funcionarios/{funcionarioId}/consumos-ia")
public class ConsumoEquipeController {

    private final ConsultarConsumoEquipeUseCase consumos;

    public ConsumoEquipeController(ConsultarConsumoEquipeUseCase consumos) {
        this.consumos = consumos;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PaginaConsumoIa> listar(
            @PathVariable @NotBlank @Size(max = 64) String empresaId,
            @PathVariable @NotBlank @Size(max = 64) String departamentoId,
            @PathVariable @NotBlank @Size(max = 64) String funcionarioId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho
    ) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(
                consumos.consultar(
                        empresaId, departamentoId, funcionarioId, inicio, fim, pagina, tamanho
                )
        );
    }
}
