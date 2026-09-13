package espm.qsoftaigovernance.gatewayia.application;

import java.util.Objects;

/** Erro normalizado que evita propagar mensagens e tipos específicos do fornecedor. */
public class FalhaProvedorIaException extends RuntimeException {

    private final Tipo tipo;
    private final boolean temporaria;
    private final String codigoExterno;

    public FalhaProvedorIaException(Tipo tipo, boolean temporaria, String codigoExterno) {
        this(tipo, temporaria, codigoExterno, null);
    }

    public FalhaProvedorIaException(Tipo tipo, boolean temporaria, String codigoExterno, Throwable causa) {
        super(mensagemSegura(tipo), causa);
        this.tipo = Objects.requireNonNull(tipo, "O tipo da falha é obrigatório");
        this.temporaria = temporaria;
        this.codigoExterno = codigoExterno;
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

    private static String mensagemSegura(Tipo tipo) {
        return switch (Objects.requireNonNull(tipo, "O tipo da falha é obrigatório")) {
            case CONFIGURACAO -> "O provedor de IA não está configurado";
            case AUTENTICACAO -> "O provedor de IA rejeitou a autenticação";
            case REQUISICAO_INVALIDA -> "O provedor de IA rejeitou a solicitação";
            case LIMITE -> "O limite do provedor de IA foi atingido";
            case INDISPONIVEL -> "O provedor de IA está indisponível";
            case TEMPO_ESGOTADO -> "O provedor de IA excedeu o tempo limite";
            case RESPOSTA_INVALIDA -> "O provedor de IA retornou uma resposta inválida";
        };
    }

    public enum Tipo {
        CONFIGURACAO,
        AUTENTICACAO,
        REQUISICAO_INVALIDA,
        LIMITE,
        INDISPONIVEL,
        TEMPO_ESGOTADO,
        RESPOSTA_INVALIDA
    }
}
