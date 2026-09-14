package espm.qsoftaigovernance.governanca.application;

/** Valida os campos de um consumo sem persistir o registro final. */
public interface ValidarConsumoIaUseCase {

    void validar(RegistrarConsumoIaCommand comando);
}
