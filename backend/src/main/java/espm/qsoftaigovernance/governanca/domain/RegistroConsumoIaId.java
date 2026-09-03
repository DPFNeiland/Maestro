package espm.qsoftaigovernance.governanca.domain;

/** Identificador do registro de consumo recebido das fontes de uso de IA. */
public record RegistroConsumoIaId(String valor) {

    private static final int TAMANHO_MAXIMO = 64;

    public RegistroConsumoIaId {
        if (valor == null) {
            throw new IllegalArgumentException("O identificador do consumo é obrigatório");
        }
        TextoConsumoIa.validar(valor);
        valor = valor.trim();
        if (valor.isEmpty()) {
            throw new IllegalArgumentException("O identificador do consumo não pode ser vazio");
        }
        if (valor.length() > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException("O identificador do consumo deve ter no máximo 64 caracteres");
        }
    }
}
