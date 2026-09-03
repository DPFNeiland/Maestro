package espm.qsoftaigovernance.governanca.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/** Registro imutável dos metadados permitidos de uma utilização de IA. */
public final class RegistroConsumoIa {

    private static final BigDecimal LATENCIA_MAXIMA_MS = new BigDecimal("999999999.999");

    private final RegistroConsumoIaId id;
    private final LocalDateTime ocorridoEm;
    private final String colaboradorId;
    private final String empresaId;
    private final String departamentoId;
    private final String ferramentaId;
    private final String modeloId;
    private final String aplicacao;
    private final int quantidadeRequisicoes;
    private final long tokensEntrada;
    private final long tokensSaida;
    private final BigDecimal latenciaMs;
    private final StatusConsumoIa status;
    private final String projetoId;
    private final String centroCusto;

    public RegistroConsumoIa(
            RegistroConsumoIaId id,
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
            StatusConsumoIa status,
            String projetoId,
            String centroCusto
    ) {
        if (id == null) {
            throw new IllegalArgumentException("O identificador do consumo é obrigatório");
        }
        if (ocorridoEm == null) {
            throw new IllegalArgumentException("A data e hora do consumo são obrigatórias");
        }
        // Faixa do contrato (ano de quatro dígitos), compatível com a persistência.
        if (ocorridoEm.getYear() < 1 || ocorridoEm.getYear() > 9999) {
            throw new IllegalArgumentException("O ano do consumo deve estar entre 0001 e 9999");
        }

        this.id = id;
        this.ocorridoEm = ocorridoEm;
        this.colaboradorId = normalizarObrigatorio(colaboradorId, "colaborador", 64);
        this.empresaId = normalizarObrigatorio(empresaId, "empresa", 64);
        this.departamentoId = normalizarObrigatorio(departamentoId, "departamento", 64);
        this.ferramentaId = normalizarObrigatorio(ferramentaId, "ferramenta de IA", 64);
        this.modeloId = normalizarObrigatorio(modeloId, "modelo de IA", 64);
        this.aplicacao = normalizarObrigatorio(aplicacao, "aplicação", 150);
        this.quantidadeRequisicoes = validarNaoNegativo(
                quantidadeRequisicoes,
                "A quantidade de requisições"
        );
        this.tokensEntrada = validarNaoNegativo(tokensEntrada, "A quantidade de tokens de entrada");
        this.tokensSaida = validarNaoNegativo(tokensSaida, "A quantidade de tokens de saída");
        this.latenciaMs = validarLatenciaOpcional(latenciaMs);
        if (status == null) {
            throw new IllegalArgumentException("O status do consumo de IA é obrigatório");
        }
        this.status = status;
        this.projetoId = normalizarOpcional(projetoId, "projeto", 64);
        this.centroCusto = normalizarOpcional(centroCusto, "centro de custo", 100);
    }

    public RegistroConsumoIaId id() {
        return id;
    }

    public LocalDateTime ocorridoEm() {
        return ocorridoEm;
    }

    public String colaboradorId() {
        return colaboradorId;
    }

    public String empresaId() {
        return empresaId;
    }

    public String departamentoId() {
        return departamentoId;
    }

    public String ferramentaId() {
        return ferramentaId;
    }

    public String modeloId() {
        return modeloId;
    }

    public String aplicacao() {
        return aplicacao;
    }

    public int quantidadeRequisicoes() {
        return quantidadeRequisicoes;
    }

    public long tokensEntrada() {
        return tokensEntrada;
    }

    public long tokensSaida() {
        return tokensSaida;
    }

    public BigDecimal latenciaMs() {
        return latenciaMs;
    }

    public StatusConsumoIa status() {
        return status;
    }

    public String projetoId() {
        return projetoId;
    }

    public String centroCusto() {
        return centroCusto;
    }

    private static String normalizarObrigatorio(String valor, String campo, int tamanhoMaximo) {
        if (valor == null) {
            throw new IllegalArgumentException("O identificador ou valor de " + campo + " é obrigatório");
        }
        TextoConsumoIa.validar(valor);
        var normalizado = valor.trim();
        if (normalizado.isEmpty()) {
            throw new IllegalArgumentException("O identificador ou valor de " + campo + " não pode ser vazio");
        }
        if (normalizado.length() > tamanhoMaximo) {
            throw new IllegalArgumentException(
                    "O identificador ou valor de " + campo + " deve ter no máximo " + tamanhoMaximo + " caracteres"
            );
        }
        return normalizado;
    }

    private static String normalizarOpcional(String valor, String campo, int tamanhoMaximo) {
        if (valor == null) {
            return null;
        }
        TextoConsumoIa.validar(valor);
        if (valor.isBlank()) {
            return null;
        }
        var normalizado = valor.trim();
        if (normalizado.length() > tamanhoMaximo) {
            throw new IllegalArgumentException(
                    "O identificador de " + campo + " deve ter no máximo " + tamanhoMaximo + " caracteres"
            );
        }
        return normalizado;
    }

    private static int validarNaoNegativo(Integer valor, String campo) {
        if (valor == null) {
            throw new IllegalArgumentException(campo + " é obrigatória");
        }
        if (valor < 0) {
            throw new IllegalArgumentException(campo + " não pode ser negativa");
        }
        return valor;
    }

    private static long validarNaoNegativo(Long valor, String campo) {
        if (valor == null) {
            throw new IllegalArgumentException(campo + " é obrigatória");
        }
        if (valor < 0) {
            throw new IllegalArgumentException(campo + " não pode ser negativa");
        }
        return valor;
    }

    private static BigDecimal validarLatenciaOpcional(BigDecimal valor) {
        if (valor == null) {
            return null;
        }
        if (valor.signum() < 0) {
            throw new IllegalArgumentException("A latência não pode ser negativa");
        }

        // Evita expandir expoentes positivos antes de rejeitar valores fora do limite.
        if (valor.compareTo(LATENCIA_MAXIMA_MS) > 0) {
            throw new IllegalArgumentException("A latência deve ser menor ou igual a 999999999.999 ms");
        }

        // Zero e zeros finais não exigem divisões por potências enormes de dez.
        var significativo = valor.stripTrailingZeros();
        if (significativo.scale() > 3) {
            throw new IllegalArgumentException("A latência deve possuir no máximo 3 casas decimais");
        }
        return significativo.setScale(3, RoundingMode.UNNECESSARY);
    }
}
