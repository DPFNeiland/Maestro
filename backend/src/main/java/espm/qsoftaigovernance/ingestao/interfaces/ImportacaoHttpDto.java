package espm.qsoftaigovernance.ingestao.interfaces;

import espm.qsoftaigovernance.governanca.application.RegistrarConsumoIaCommand;
import espm.qsoftaigovernance.ingestao.application.FluxoImportacaoUseCase.Linha;
import espm.qsoftaigovernance.ingestao.application.FluxoImportacaoUseCase.Lote;
import espm.qsoftaigovernance.ingestao.application.FluxoImportacaoUseCase.PaginaLotes;
import espm.qsoftaigovernance.ingestao.application.FluxoImportacaoUseCase.Preview;
import espm.qsoftaigovernance.ingestao.application.FluxoImportacaoUseCase.StatusLote;
import espm.qsoftaigovernance.ingestao.application.TipoArquivoCsv;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

/** DTOs estáveis do contrato HTTP, independentes dos objetos serializados pela aplicação. */
public final class ImportacaoHttpDto {

    private ImportacaoHttpDto() {
    }

    static LoteResponse lote(Lote lote) {
        return new LoteResponse(
                lote.id(), lote.empresaId(), lote.nomeArquivo(), lote.tipoArquivo(), lote.versaoEsquema(),
                lote.sha256(), lote.versaoProcessamento(), lote.loteAnteriorId(), lote.loteDuplicadoDeId(),
                lote.status(),
                lote.totalLinhas(), lote.linhasValidas(), lote.linhasInvalidas(), lote.criadoEm(),
                lote.confirmadoEm(), lote.canceladoEm()
        );
    }

    static PreviewResponse preview(Preview preview) {
        return new PreviewResponse(
                preview.loteId(), preview.status(), preview.linhas().stream().map(ImportacaoHttpDto::linha).toList(),
                preview.pagina(), preview.tamanho(), preview.totalElementos(), preview.totalPaginas()
        );
    }

    static PaginaLotesResponse pagina(PaginaLotes pagina) {
        return new PaginaLotesResponse(
                pagina.itens().stream().map(ImportacaoHttpDto::lote).toList(),
                pagina.pagina(), pagina.tamanho(), pagina.totalElementos(), pagina.totalPaginas()
        );
    }

    private static LinhaPreviewResponse linha(Linha linha) {
        return new LinhaPreviewResponse(
                linha.numero(), linha.valida(), linha.erro(),
                linha.consumoIa() != null ? consumo(linha.consumoIa()) : linha.registro()
        );
    }

    private static ConsumoIaResponse consumo(RegistrarConsumoIaCommand comando) {
        return new ConsumoIaResponse(
                comando.id(), comando.ocorridoEm(), comando.colaboradorId(), comando.empresaId(),
                comando.departamentoId(), comando.ferramentaId(), comando.modeloId(), comando.aplicacao(),
                comando.quantidadeRequisicoes(), comando.tokensEntrada(), comando.tokensSaida(), comando.latenciaMs(),
                comando.status(), comando.projetoId(), comando.centroCusto()
        );
    }

    public record LoteResponse(
            String id,
            String empresaId,
            String nomeArquivo,
            TipoArquivoCsv tipoArquivo,
            String versaoEsquema,
            String sha256,
            int versaoProcessamento,
            String loteAnteriorId,
            String loteDuplicadoDeId,
            StatusLote status,
            int totalLinhas,
            int linhasValidas,
            int linhasInvalidas,
            Instant criadoEm,
            Instant confirmadoEm,
            Instant canceladoEm
    ) {
    }

    public record LinhaPreviewResponse(
            int numero,
            boolean valida,
            String erro,
            Object dados
    ) {
    }

    public record ConsumoIaResponse(
            String id,
            LocalDateTime ocorridoEm,
            String colaboradorId,
            String empresaId,
            String departamentoId,
            String ferramentaId,
            String modeloId,
            String aplicacao,
            Integer quantidadeRequisicoes,
            Long tokensEntrada,
            Long tokensSaida,
            BigDecimal latenciaMs,
            String status,
            String projetoId,
            String centroCusto
    ) {
    }

    public record PreviewResponse(
            String loteId,
            StatusLote status,
            List<LinhaPreviewResponse> linhas,
            int pagina,
            int tamanho,
            long totalElementos,
            int totalPaginas
    ) {
    }

    public record PaginaLotesResponse(
            List<LoteResponse> itens,
            int pagina,
            int tamanho,
            long totalElementos,
            int totalPaginas
    ) {
    }
}
