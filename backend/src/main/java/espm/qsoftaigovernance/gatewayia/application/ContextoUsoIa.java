package espm.qsoftaigovernance.gatewayia.application;

import espm.qsoftaigovernance.gatewayia.domain.MetadadoUsoIa.CategoriaRisco;

/** Identidade e classificação permitidas para auditar uma chamada de IA. */
public record ContextoUsoIa(
        String tenantId,
        String usuarioId,
        CategoriaRisco categoriaRisco
) {

    public ContextoUsoIa {
        tenantId = identificadorObrigatorio(tenantId, "tenant");
        usuarioId = identificadorObrigatorio(usuarioId, "usuário");
    }

    private static String identificadorObrigatorio(String valor, String nome) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("O identificador de " + nome + " é obrigatório");
        }
        var normalizado = valor.strip();
        if (normalizado.length() > 64 || normalizado.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("O identificador de " + nome + " é inválido");
        }
        return normalizado;
    }
}
