package espm.qsoftaigovernance.governanca.application;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Dados necessários para registrar metadados de consumo de IA. */
public record RegistrarConsumoIaCommand(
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
