package espm.qsoftaigovernance.governanca.application;

/** Identifica somente rejeições esperadas na construção dos dados de consumo. */
public final class ConsumoIaInvalidoException extends IllegalArgumentException {

    public ConsumoIaInvalidoException(String mensagem) {
        super(mensagem);
    }

    public ConsumoIaInvalidoException(IllegalArgumentException causa) {
        super(causa.getMessage(), causa);
    }
}
