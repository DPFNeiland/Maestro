package espm.qsoftaigovernance.governanca.application;

/** Indica uma tentativa de registrar novamente o mesmo evento de consumo. */
public final class ConsumoIaDuplicadoException extends IllegalStateException {

    public ConsumoIaDuplicadoException(String registroId) {
        super("Já existe um consumo de IA com o identificador " + registroId);
    }

    public ConsumoIaDuplicadoException(String registroId, Throwable causa) {
        super("Já existe um consumo de IA com o identificador " + registroId, causa);
    }
}
