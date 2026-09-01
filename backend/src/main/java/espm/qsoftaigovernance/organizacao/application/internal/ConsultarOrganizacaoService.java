package espm.qsoftaigovernance.organizacao.application.internal;

import espm.qsoftaigovernance.organizacao.application.ConsultarOrganizacaoUseCase;
import espm.qsoftaigovernance.organizacao.application.OrganizacaoResumo;
import espm.qsoftaigovernance.organizacao.application.spi.OrganizacaoRepository;
import espm.qsoftaigovernance.organizacao.domain.OrganizacaoId;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Coordena a consulta sem depender de detalhes de persistência. */
public final class ConsultarOrganizacaoService implements ConsultarOrganizacaoUseCase {

    private final OrganizacaoRepository organizacaoRepository;

    public ConsultarOrganizacaoService(OrganizacaoRepository organizacaoRepository) {
        this.organizacaoRepository = Objects.requireNonNull(
                organizacaoRepository,
                "O repositório de organizações é obrigatório"
        );
    }

    @Override
    public Optional<OrganizacaoResumo> consultarPorId(UUID organizacaoId) {
        if (organizacaoId == null) {
            throw new IllegalArgumentException("O identificador da organização é obrigatório");
        }

        return organizacaoRepository.buscarPorId(new OrganizacaoId(organizacaoId))
                .map(organizacao -> new OrganizacaoResumo(
                        organizacao.id().valor(),
                        organizacao.nome()
                ));
    }
}
