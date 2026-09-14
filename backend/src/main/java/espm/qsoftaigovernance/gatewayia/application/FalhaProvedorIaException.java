package espm.qsoftaigovernance.gatewayia.application;

import java.util.Objects;

/** Erro normalizado que evita propagar mensagens e tipos específicos do fornecedor. */
public class FalhaProvedorIaException extends RuntimeException {

    private final Tipo tipo;
    private final boolean temporaria;
    private final String codigoExterno;
    private final String requisicaoExternaId;

    public FalhaProvedorIaException(Tipo tipo, boolean temporaria, String codigoExterno) {
        this(tipo, temporaria, codigoExterno, null, null);
    }

    public FalhaProvedorIaException(Tipo tipo, boolean temporaria, String codigoExterno, Throwable causa) {
        this(tipo, temporaria, codigoExterno, null, causa);
    }

    public FalhaProvedorIaException(
            Tipo tipo,
            boolean temporaria,
            String codigoExterno,
            String requisicaoExternaId,
            Throwable causa
    ) {
        super(mensagemSegura(tipo), causa);
        this.tipo = Objects.requireNonNull(tipo, "O tipo da falha é obrigatório");
        this.temporaria = temporaria;
        this.codigoExterno = codigoExterno;
        this.requisicaoExternaId = requisicaoExternaId;
    }

    public Tipo tipo() {
        return tipo;
    }

    public boolean temporaria() {
        return temporaria;
    }

    public String codigoExterno() {
        return codigoExterno;
    }

    public String requisicaoExternaId() {
        return requisicaoExternaId;
    }

    private static String mensagemSegura(Tipo tipo) {
        return switch (Objects.requireNonNull(tipo, "O tipo da falha é obrigatório")) {
            case CONFIGURACAO -> "O provedor de IA não está configurado";
            case AUTENTICACAO -> "O provedor de IA rejeitou a autenticação";
            case ACESSO_NEGADO -> "O provedor de IA negou o acesso";
            case REQUISICAO_INVALIDA -> "A solicitação de IA é inválida";
            case LIMITE -> "O limite do provedor de IA foi atingido";
            case INDISPONIVEL -> "O provedor de IA está indisponível";
            case TEMPO_ESGOTADO -> "O provedor de IA excedeu o tempo limite";
            case CIRCUITO_ABERTO -> "O provedor de IA está temporariamente indisponível";
            case PROCESSAMENTO_FALHOU -> "O provedor de IA não concluiu o processamento";
            case PROCESSAMENTO_CANCELADO -> "O processamento da solicitação de IA foi cancelado";
            case RESPOSTA_INVALIDA -> "O provedor de IA retornou uma resposta inválida";
        };
    }

    public enum Tipo {
        CONFIGURACAO,
        AUTENTICACAO,
        ACESSO_NEGADO,
        REQUISICAO_INVALIDA,
        LIMITE,
        INDISPONIVEL,
        TEMPO_ESGOTADO,
        CIRCUITO_ABERTO,
        PROCESSAMENTO_FALHOU,
        PROCESSAMENTO_CANCELADO,
        RESPOSTA_INVALIDA
    }
}
