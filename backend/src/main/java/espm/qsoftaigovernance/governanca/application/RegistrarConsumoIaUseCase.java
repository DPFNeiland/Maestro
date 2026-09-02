package espm.qsoftaigovernance.governanca.application;

/** Porta de entrada para gravação de consumo de tokens e IA. */
public interface RegistrarConsumoIaUseCase {

    ConsumoIaDetalhe registrar(RegistrarConsumoIaCommand comando);
}
