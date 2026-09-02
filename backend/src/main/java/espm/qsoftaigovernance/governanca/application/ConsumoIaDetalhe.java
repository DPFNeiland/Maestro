package espm.qsoftaigovernance.governanca.application;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Projeção de leitura de um registro de consumo de IA. */
public record ConsumoIaDetalhe(
        String id,
        LocalDateTime ocorridoEm,
        String colaboradorId,
        String empresaId,
        String departamentoId,
        String ferramentaId,
        String modeloId,
        String aplicacao,
        int quantidadeRequisicoes,
        long tokensEntrada,
        long tokensSaida,
        BigDecimal latenciaMs,
        String status,
        String projetoId,
        String centroCusto
) {
}
