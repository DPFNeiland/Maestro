package espm.qsoftaigovernance.ingestao.interfaces;

import espm.qsoftaigovernance.identidade.application.EscopoEmpresaUseCase;
import espm.qsoftaigovernance.ingestao.application.FluxoImportacaoUseCase;
import espm.qsoftaigovernance.ingestao.application.FluxoImportacaoUseCase.AnalisarArquivoCommand;
import espm.qsoftaigovernance.ingestao.application.ImportacaoException;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

import static espm.qsoftaigovernance.ingestao.application.FluxoImportacaoUseCase.StatusLote.DUPLICADO;
import static espm.qsoftaigovernance.ingestao.application.ImportacaoException.Tipo.REQUISICAO_INVALIDA;

/** Contrato HTTP autenticado do fluxo de importação com preview. */
@RestController
@RequestMapping("/api/v1/importacoes")
public class ImportacaoController {

    private final FluxoImportacaoUseCase fluxo;
    private final EscopoEmpresaUseCase escopoEmpresa;

    public ImportacaoController(FluxoImportacaoUseCase fluxo, EscopoEmpresaUseCase escopoEmpresa) {
        this.fluxo = fluxo;
        this.escopoEmpresa = escopoEmpresa;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ImportacaoHttpDto.LoteResponse> analisar(
            @RequestParam("empresaId") String empresaId,
            @RequestParam(value = "loteAnteriorId", required = false) String loteAnteriorId,
            @RequestPart("arquivo") MultipartFile arquivo,
            JwtAuthenticationToken autenticacao
    ) {
        escopoEmpresa.exigirAcesso(empresaId);
        var lote = fluxo.analisar(new AnalisarArquivoCommand(
                empresaId, autenticacao.getToken().getSubject(), arquivo.getOriginalFilename(), conteudo(arquivo),
                loteAnteriorId
        ));
        if (lote.status() == DUPLICADO) {
            return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(ImportacaoHttpDto.lote(lote));
        }
        var localizacao = UriComponentsBuilder.fromPath("/api/v1/importacoes/{loteId}")
                .queryParam("empresaId", empresaId).buildAndExpand(lote.id()).encode().toUri();
        return ResponseEntity.created(localizacao)
                .cacheControl(CacheControl.noStore()).body(ImportacaoHttpDto.lote(lote));
    }

    @GetMapping(value = "/{loteId}/preview", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ImportacaoHttpDto.PreviewResponse> preview(
            @PathVariable String loteId,
            @RequestParam String empresaId,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho
    ) {
        escopoEmpresa.exigirAcesso(empresaId);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ImportacaoHttpDto.preview(fluxo.consultarPreview(empresaId, loteId, pagina, tamanho)));
    }

    @PostMapping(value = "/{loteId}/confirmacao", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ImportacaoHttpDto.LoteResponse> confirmar(
            @PathVariable String loteId, @RequestParam String empresaId
    ) {
        escopoEmpresa.exigirAcesso(empresaId);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ImportacaoHttpDto.lote(fluxo.confirmar(empresaId, loteId)));
    }

    @PostMapping(value = "/{loteId}/cancelamento", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ImportacaoHttpDto.LoteResponse> cancelar(
            @PathVariable String loteId, @RequestParam String empresaId
    ) {
        escopoEmpresa.exigirAcesso(empresaId);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ImportacaoHttpDto.lote(fluxo.cancelar(empresaId, loteId)));
    }

    @GetMapping(value = "/{loteId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ImportacaoHttpDto.LoteResponse> consultar(
            @PathVariable String loteId, @RequestParam String empresaId
    ) {
        escopoEmpresa.exigirAcesso(empresaId);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ImportacaoHttpDto.lote(fluxo.consultar(empresaId, loteId)));
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ImportacaoHttpDto.PaginaLotesResponse> historico(
            @RequestParam String empresaId,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho
    ) {
        escopoEmpresa.exigirAcesso(empresaId);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(ImportacaoHttpDto.pagina(fluxo.consultarHistorico(empresaId, pagina, tamanho)));
    }

    private static byte[] conteudo(MultipartFile arquivo) {
        try {
            return arquivo.getBytes();
        } catch (IOException exception) {
            throw new ImportacaoException(REQUISICAO_INVALIDA, "Não foi possível ler o arquivo enviado.");
        }
    }
}
