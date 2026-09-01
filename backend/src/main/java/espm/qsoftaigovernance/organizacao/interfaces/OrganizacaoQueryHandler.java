package espm.qsoftaigovernance.organizacao.interfaces;

import espm.qsoftaigovernance.organizacao.application.ConsultarOrganizacaoUseCase;
import espm.qsoftaigovernance.organizacao.application.OrganizacaoResumo;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Adaptador de entrada independente do protocolo HTTP definitivo. */
public final class OrganizacaoQueryHandler {

    private final ConsultarOrganizacaoUseCase consultarOrganizacao;

    public OrganizacaoQueryHandler(ConsultarOrganizacaoUseCase consultarOrganizacao) {
        this.consultarOrganizacao = Objects.requireNonNull(
                consultarOrganizacao,
                "O caso de uso de consulta é obrigatório"
        );
    }

    public Optional<OrganizacaoResumo> consultar(UUID organizacaoId) {
        return consultarOrganizacao.consultarPorId(organizacaoId);
    }
}
