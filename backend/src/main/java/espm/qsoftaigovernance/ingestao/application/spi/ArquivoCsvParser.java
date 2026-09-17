package espm.qsoftaigovernance.ingestao.application.spi;

import espm.qsoftaigovernance.ingestao.application.FluxoImportacaoUseCase.Linha;
import espm.qsoftaigovernance.ingestao.application.TipoArquivoCsv;

import java.util.List;

/** Porta para identificação e validação estrutural dos CSVs do MVP. */
public interface ArquivoCsvParser {

    Resultado analisar(String nomeArquivo, byte[] conteudo, String empresaId);

    record Resultado(TipoArquivoCsv tipo, String versao, List<Linha> linhas) {
    }
}
