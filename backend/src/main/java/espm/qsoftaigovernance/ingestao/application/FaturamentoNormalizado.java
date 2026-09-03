package espm.qsoftaigovernance.ingestao.application;

import java.math.BigDecimal;

/**
 * Representa a semântica original de uma linha de faturamento após desfazer
 * as substituições técnicas realizadas na exportação tratada.
 */
public record FaturamentoNormalizado(
        String modeloId,
        String centroCusto,
        BigDecimal custoOriginal,
        String moedaOriginal,
        BigDecimal custoNormalizadoUsd
) {
}
