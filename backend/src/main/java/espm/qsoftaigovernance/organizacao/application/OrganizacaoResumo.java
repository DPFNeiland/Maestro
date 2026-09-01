package espm.qsoftaigovernance.organizacao.application;

import java.util.UUID;

/** Resultado público do caso de uso, sem expor a entidade de domínio. */
public record OrganizacaoResumo(UUID id, String nome) {
}
