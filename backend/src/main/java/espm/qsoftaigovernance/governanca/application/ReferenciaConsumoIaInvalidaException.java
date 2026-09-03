package espm.qsoftaigovernance.governanca.application;

/** Uma referência do consumo não existe ou não pertence ao contexto informado. */
public final class ReferenciaConsumoIaInvalidaException extends RuntimeException {

    public ReferenciaConsumoIaInvalidaException(Throwable causa) {
        super("Uma referência do consumo de IA é inexistente ou incompatível", causa);
    }
}
