package espm.qsoftaigovernance.identidade.application;

/** Papéis mínimos necessários ao ciclo de autenticação do MVP. */
public enum PapelAcesso {
    PLATFORM_ADMIN,
    TENANT_ADMIN,
    MANAGER,
    COLLABORATOR,
    TENANT_USER
}
