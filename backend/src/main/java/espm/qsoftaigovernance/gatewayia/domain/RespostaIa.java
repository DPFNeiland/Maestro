package espm.qsoftaigovernance.gatewayia.domain;

import java.time.Duration;

/** Saída normalizada do gateway, sem expor objetos específicos do provedor. */
public record RespostaIa(
        String provedor,
        String requisicaoId,
        String modelo,
        String texto,
        UsoTokens usoTokens,
        Duration latencia
) {

    public RespostaIa {
        exigirTexto(provedor, "O provedor é obrigatório");
        exigirTexto(requisicaoId, "O identificador da requisição é obrigatório");
        exigirTexto(modelo, "O modelo é obrigatório");
        if (texto == null) {
            throw new IllegalArgumentException("O texto da resposta é obrigatório");
        }
        if (usoTokens == null) {
            throw new IllegalArgumentException("O uso de tokens é obrigatório");
        }
        if (latencia == null || latencia.isNegative()) {
            throw new IllegalArgumentException("A latência não pode ser nula ou negativa");
        }
    }

    private static void exigirTexto(String valor, String mensagem) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensagem);
        }
    }

    /** Contadores no contrato interno do gateway. */
    public record UsoTokens(long entrada, long saida, long total) {

        public UsoTokens {
            if (entrada < 0 || saida < 0 || total < 0) {
                throw new IllegalArgumentException("Os contadores de tokens não podem ser negativos");
            }
            if (total < entrada + saida) {
                throw new IllegalArgumentException("O total de tokens não pode ser menor que entrada e saída");
            }
        }
    }
}
