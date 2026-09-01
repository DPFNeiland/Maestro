package espm.qsoftaigovernance.organizacao.application;

import java.util.Optional;
import java.util.UUID;

/** Porta pública para consulta de uma organização. */
public interface ConsultarOrganizacaoUseCase {

    Optional<OrganizacaoResumo> consultarPorId(UUID organizacaoId);
}
