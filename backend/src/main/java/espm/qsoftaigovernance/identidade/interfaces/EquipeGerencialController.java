package espm.qsoftaigovernance.identidade.interfaces;

import espm.qsoftaigovernance.identidade.application.ConsultarEquipeGerencialUseCase;
import espm.qsoftaigovernance.identidade.application.ConsultarEquipeGerencialUseCase.FuncionarioDetalhe;
import espm.qsoftaigovernance.identidade.application.ConsultarEquipeGerencialUseCase.PaginaFuncionarios;
import espm.qsoftaigovernance.identidade.application.RecursoForaDoEscopoException;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/v1/empresas/{empresaId}/departamentos/{departamentoId}/funcionarios")
public class EquipeGerencialController {

    private final ConsultarEquipeGerencialUseCase equipe;

    public EquipeGerencialController(ConsultarEquipeGerencialUseCase equipe) {
        this.equipe = equipe;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PaginaFuncionarios> listar(
            @PathVariable @NotBlank @Size(max = 64) String empresaId,
            @PathVariable @NotBlank @Size(max = 64) String departamentoId,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho
    ) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(equipe.listar(empresaId, departamentoId, pagina, tamanho));
    }

    @GetMapping(value = "/{funcionarioId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<FuncionarioDetalhe> consultar(
            @PathVariable @NotBlank @Size(max = 64) String empresaId,
            @PathVariable @NotBlank @Size(max = 64) String departamentoId,
            @PathVariable @NotBlank @Size(max = 64) String funcionarioId
    ) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(equipe.consultar(empresaId, departamentoId, funcionarioId)
                        .orElseThrow(RecursoForaDoEscopoException::new));
    }
}
