package espm.qsoftaigovernance.gatewayia.domain;

/** Entrada independente do formato de qualquer provedor de IA. */
public record SolicitacaoIa(
        String modelo,
        String entrada,
        int maximoTokensSaida
) {

    public SolicitacaoIa {
        modelo = modelo == null || modelo.isBlank() ? null : modelo.strip();
        if (entrada == null || entrada.isBlank()) {
            throw new IllegalArgumentException("A entrada da solicitação de IA é obrigatória");
        }
        if (maximoTokensSaida <= 0) {
            throw new IllegalArgumentException("O máximo de tokens de saída deve ser positivo");
        }
    }
}
