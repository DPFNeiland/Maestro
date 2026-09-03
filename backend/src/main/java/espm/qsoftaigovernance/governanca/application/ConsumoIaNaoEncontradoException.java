package espm.qsoftaigovernance.governanca.application;

/** Não diferencia ausência do registro de ausência no escopo consultado. */
public final class ConsumoIaNaoEncontradoException extends RuntimeException {

    public ConsumoIaNaoEncontradoException() {
        super("Consumo de IA não encontrado no escopo consultado");
    }
}
