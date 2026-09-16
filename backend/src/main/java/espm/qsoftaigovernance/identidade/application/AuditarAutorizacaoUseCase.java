package espm.qsoftaigovernance.identidade.application;

public interface AuditarAutorizacaoUseCase {

    void registrarNegado(String usuarioId, String empresaId, String origem);
}
