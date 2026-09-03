package espm.qsoftaigovernance.ingestao.application;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Set;

/**
 * Converte as convenções da exportação tratada para a semântica definida no
 * dicionário oficial da base. Sentinelas nunca atravessam a fronteira de ingestão.
 */
public final class NormalizadorBaseTratada {

    private static final BigDecimal NOTA_MINIMA = BigDecimal.ZERO;
    private static final BigDecimal NOTA_MAXIMA = new BigDecimal("100");
    private static final Set<String> STATUS_TREINAMENTO = Set.of(
            "CONCLUIDO",
            "EM_ANDAMENTO",
            "NAO_INICIADO",
            "ABANDONADO"
    );
    private static final Set<String> TIPOS_COBRANCA = Set.of("POR_TOKEN", "LICENCA_FIXA");
    private static final Set<String> TIPOS_LICENCIAMENTO = Set.of(
            "POR_USUARIO_(ASSINATURA)",
            "CONSUMO_(PAY-AS-YOU-GO)"
    );
    private static final Set<String> MOEDAS = Set.of("BRL", "USD");

    private NormalizadorBaseTratada() {
    }

    public static BigDecimal normalizarLatenciaMs(String valor) {
        var normalizado = textoOpcional(valor);
        if (normalizado == null || normalizado.equals("-1")) {
            return null;
        }
        return decimalNaoNegativo(normalizado, "latência");
    }

    public static String normalizarModeloFaturamentoId(String valor) {
        var normalizado = textoOpcional(valor);
        if (normalizado == null || canonizar(normalizado).equals("NAO_ESPECIFICADO")) {
            return null;
        }
        return normalizado;
    }

    public static String normalizarCentroCusto(String valor) {
        var normalizado = textoOpcional(valor);
        if (normalizado == null || canonizar(normalizado).equals("NAO_ATRIBUIDO")) {
            return null;
        }
        return normalizado;
    }

    public static BigDecimal normalizarPrecoPorMilTokens(String valor, String tipoCobranca) {
        var tipoNormalizado = validarCodigo(tipoCobranca, "tipo de cobrança", TIPOS_COBRANCA);
        if (tipoNormalizado.equals("LICENCA_FIXA")) {
            return null;
        }

        var normalizado = textoOpcional(valor);
        return normalizado == null
                ? null
                : decimalNaoNegativo(normalizado, "preço por mil tokens");
    }

    public static BigDecimal normalizarNotaTreinamento(String valor, String statusConclusao) {
        var statusNormalizado = validarCodigo(
                statusConclusao,
                "status de conclusão",
                STATUS_TREINAMENTO
        );
        if (!statusNormalizado.equals("CONCLUIDO")) {
            return null;
        }

        var nota = decimalObrigatorio(valor, "nota de treinamento");
        if (nota.compareTo(NOTA_MINIMA) < 0 || nota.compareTo(NOTA_MAXIMA) > 0) {
            throw new IllegalArgumentException("A nota de treinamento deve estar entre 0 e 100");
        }
        return nota;
    }

    public static BigDecimal normalizarQuantidadeRevisoes(
            String valor,
            boolean capturadoNaOrigem
    ) {
        if (!capturadoNaOrigem) {
            return null;
        }
        return decimalNaoNegativo(
                textoObrigatorio(valor, "quantidade de revisões"),
                "quantidade de revisões"
        );
    }

    public static boolean derivarAssinatura(String tipoLicenciamento) {
        return validarCodigo(
                tipoLicenciamento,
                "tipo de licenciamento",
                TIPOS_LICENCIAMENTO
        ).equals("POR_USUARIO_(ASSINATURA)");
    }

    public static FaturamentoNormalizado normalizarFaturamento(
            String modeloId,
            String centroCusto,
            String custoTotal,
            String moedaInformada,
            String custoNormalizadoUsd
    ) {
        var modeloNormalizado = normalizarModeloFaturamentoId(modeloId);
        var custoOriginal = decimalObrigatorio(custoTotal, "custo total");
        var custoUsd = decimalObrigatorio(custoNormalizadoUsd, "custo normalizado em USD");
        var moeda = validarCodigo(moedaInformada, "moeda", MOEDAS);

        // O dicionário define cobranças sem modelo como licenças originalmente faturadas em BRL.
        var moedaOriginal = modeloNormalizado == null ? "BRL" : moeda;

        return new FaturamentoNormalizado(
                modeloNormalizado,
                normalizarCentroCusto(centroCusto),
                custoOriginal,
                moedaOriginal,
                custoUsd
        );
    }

    private static BigDecimal decimalObrigatorio(String valor, String campo) {
        return decimalNaoNegativo(textoObrigatorio(valor, campo), campo);
    }

    private static BigDecimal decimalNaoNegativo(String valor, String campo) {
        final BigDecimal decimal;
        try {
            decimal = new BigDecimal(valor);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("O valor de " + campo + " deve ser numérico", exception);
        }
        if (decimal.signum() < 0) {
            throw new IllegalArgumentException("O valor de " + campo + " não pode ser negativo");
        }
        return decimal;
    }

    private static String textoObrigatorio(String valor, String campo) {
        var normalizado = textoOpcional(valor);
        if (normalizado == null) {
            throw new IllegalArgumentException("O valor de " + campo + " é obrigatório");
        }
        return normalizado;
    }

    private static String textoOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private static String validarCodigo(String valor, String campo, Set<String> permitidos) {
        var normalizado = canonizar(valor);
        if (normalizado.isEmpty()) {
            throw new IllegalArgumentException("O valor de " + campo + " é obrigatório");
        }
        if (!permitidos.contains(normalizado)) {
            throw new IllegalArgumentException(
                    "O valor de " + campo + " é inválido: " + valor
            );
        }
        return normalizado;
    }

    private static String canonizar(String valor) {
        var normalizado = textoOpcional(valor);
        if (normalizado == null) {
            return "";
        }
        return Normalizer.normalize(normalizado, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("\\s+", "_")
                .toUpperCase(Locale.ROOT);
    }
}
