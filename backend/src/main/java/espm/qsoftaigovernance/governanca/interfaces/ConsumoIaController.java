package espm.qsoftaigovernance.governanca.interfaces;

import espm.qsoftaigovernance.governanca.application.ConsumoIaDetalhe;
import espm.qsoftaigovernance.governanca.application.ConsumoIaNaoEncontradoException;
import espm.qsoftaigovernance.governanca.application.ConsultarConsumoIaUseCase;
import espm.qsoftaigovernance.governanca.application.PaginaConsumoIa;
import espm.qsoftaigovernance.governanca.application.RegistrarConsumoIaUseCase;
import espm.qsoftaigovernance.identidade.application.EscopoEmpresaUseCase;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.beans.PropertyEditorSupport;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoField;

/** Adaptador local de leitura/gravação; a exposição pública depende de JWT/RBAC (ADR-005). */
@RestController
@RequestMapping("/api/v1/consumos-ia")
@Profile({"dev", "test"})
public class ConsumoIaController {

    private static final DateTimeFormatter FORMATO_DATA_CONSULTA = new DateTimeFormatterBuilder()
            .appendValue(ChronoField.YEAR, 4).appendPattern("-MM-dd'T'HH:mm:ss")
            .toFormatter().withResolverStyle(ResolverStyle.STRICT);

    private final RegistrarConsumoIaUseCase registrarConsumo;
    private final ConsultarConsumoIaUseCase consultarConsumo;
    private final EscopoEmpresaUseCase escopoEmpresa;

    public ConsumoIaController(
            RegistrarConsumoIaUseCase registrarConsumo,
            ConsultarConsumoIaUseCase consultarConsumo,
            EscopoEmpresaUseCase escopoEmpresa
    ) {
        this.registrarConsumo = registrarConsumo;
        this.consultarConsumo = consultarConsumo;
        this.escopoEmpresa = escopoEmpresa;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ConsumoIaDetalhe> registrar(@Valid @RequestBody RegistrarConsumoIaRequest request) {
        escopoEmpresa.exigirAcesso(request.empresaId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(registrarConsumo.registrar(request.paraComando()));
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ConsumoIaDetalhe> consultarPorId(
            @PathVariable("id") String id, @RequestParam("empresaId") String empresaId
    ) {
        escopoEmpresa.exigirAcesso(empresaId);
        var consumo = consultarConsumo.consultarPorId(empresaId, id)
                .orElseThrow(ConsumoIaNaoEncontradoException::new);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(consumo);
    }

    /** Alternativa para chaves de origem com caracteres reservados, como barra. */
    @GetMapping(params = "id", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ConsumoIaDetalhe> consultarPorChave(
            @RequestParam("id") String id, @RequestParam("empresaId") String empresaId
    ) {
        return consultarPorId(id, empresaId);
    }

    @GetMapping(params = "!id", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PaginaConsumoIa> consultarPorPeriodo(
            @RequestParam("empresaId") String empresaId,
            @RequestParam("inicio") LocalDateTime inicio,
            @RequestParam("fim") LocalDateTime fim,
            @RequestParam(value = "pagina", defaultValue = "0") int pagina,
            @RequestParam(value = "tamanho", defaultValue = "20") int tamanho
    ) {
        escopoEmpresa.exigirAcesso(empresaId);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(consultarConsumo.consultarPorEmpresaEPeriodo(empresaId, inicio, fim, pagina, tamanho));
    }

    /** Conversão do transporte HTTP, sem o fallback ISO que aceitaria frações de segundo. */
    @InitBinder({"inicio", "fim"})
    void configurarDatasDaConsulta(WebDataBinder binder) {
        binder.registerCustomEditor(LocalDateTime.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String texto) {
                try {
                    // Única representação de ano expandido prevista no contrato, somente para fim.
                    var formato = "fim".equals(binder.getObjectName()) && "+10000-01-01T00:00:00".equals(texto)
                            ? DateTimeFormatter.ISO_LOCAL_DATE_TIME : FORMATO_DATA_CONSULTA;
                    setValue(LocalDateTime.parse(texto, formato));
                } catch (DateTimeParseException ex) {
                    throw new IllegalArgumentException("Data deve seguir o formato uuuu-MM-dd'T'HH:mm:ss", ex);
                }
            }
        });
    }
}
