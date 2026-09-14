package espm.qsoftaigovernance.ingestao.application.spi;

import espm.qsoftaigovernance.governanca.application.RegistrarConsumoIaCommand;
import espm.qsoftaigovernance.ingestao.application.FluxoImportacaoUseCase.Linha;
import espm.qsoftaigovernance.ingestao.application.FluxoImportacaoUseCase.Lote;
import espm.qsoftaigovernance.ingestao.application.FluxoImportacaoUseCase.PaginaLotes;
import espm.qsoftaigovernance.ingestao.application.FluxoImportacaoUseCase.StatusLote;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Persistência de staging e metadados dos lotes de importação. */
public interface LoteImportacaoRepository {

    void salvar(Lote lote, String usuarioId, List<Linha> linhas);

    Optional<Lote> buscar(String empresaId, String loteId);

    List<Linha> buscarLinhas(String empresaId, String loteId, int pagina, int tamanho);

    List<RegistrarConsumoIaCommand> buscarLinhasValidas(String empresaId, String loteId);

    PaginaLotes buscarHistorico(String empresaId, int pagina, int tamanho);

    Map<String, List<String>> validarReferencias(
            String empresaId,
            List<RegistrarConsumoIaCommand> comandos
    );

    boolean transicionar(String empresaId, String loteId, StatusLote origem, StatusLote destino, Instant instante);
}
