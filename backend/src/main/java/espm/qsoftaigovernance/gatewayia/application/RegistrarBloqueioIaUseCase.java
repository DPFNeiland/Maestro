package espm.qsoftaigovernance.gatewayia.application;

/** Registra uma decisão de bloqueio sem receber ou persistir o conteúdo analisado. */
public interface RegistrarBloqueioIaUseCase {

    void registrarBloqueio(ContextoUsoIa contexto, String provedor, String modelo);
}
