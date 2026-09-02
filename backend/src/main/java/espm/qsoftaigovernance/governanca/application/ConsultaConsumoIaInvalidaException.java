package espm.qsoftaigovernance.governanca.application;

/** Identifica somente parâmetros inválidos de uma consulta de consumo. */
public final class ConsultaConsumoIaInvalidaException extends IllegalArgumentException {

    public ConsultaConsumoIaInvalidaException(IllegalArgumentException causa) {
        super(causa.getMessage(), causa);
    }
}
