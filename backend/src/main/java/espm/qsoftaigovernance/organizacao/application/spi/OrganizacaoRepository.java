package espm.qsoftaigovernance.organizacao.application.spi;

import espm.qsoftaigovernance.organizacao.domain.Organizacao;
import espm.qsoftaigovernance.organizacao.domain.OrganizacaoId;

import java.util.Optional;

/** Abstração de persistência definida pelo núcleo da aplicação. */
public interface OrganizacaoRepository {

    Optional<Organizacao> buscarPorId(OrganizacaoId organizacaoId);
}
