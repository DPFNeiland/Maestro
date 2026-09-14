package espm.qsoftaigovernance.ingestao.application.spi;

import espm.qsoftaigovernance.ingestao.application.FluxoImportacaoUseCase.Linha;

import java.util.List;

/** Porta para leitura do formato CSV aceito pelo fluxo de importação. */
public interface ArquivoConsumoIaParser {

    List<Linha> analisar(byte[] conteudo, String empresaId);
}
