package espm.qsoftaigovernance.organizacao.infrastructure;

import espm.qsoftaigovernance.organizacao.application.spi.OrganizacaoRepository;
import espm.qsoftaigovernance.organizacao.domain.Organizacao;
import espm.qsoftaigovernance.organizacao.domain.OrganizacaoId;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Adaptador mínimo usado para validar a inversão de dependência da estrutura. */
public final class OrganizacaoRepositoryEmMemoria implements OrganizacaoRepository {

    private final Map<OrganizacaoId, Organizacao> organizacoes;

    public OrganizacaoRepositoryEmMemoria(Collection<Organizacao> organizacoes) {
        Objects.requireNonNull(organizacoes, "A coleção de organizações é obrigatória");

        var indice = new HashMap<OrganizacaoId, Organizacao>();
        organizacoes.forEach(organizacao -> {
            Objects.requireNonNull(organizacao, "A organização não pode ser nula");
            indice.put(organizacao.id(), organizacao);
        });
        this.organizacoes = Map.copyOf(indice);
    }

    @Override
    public Optional<Organizacao> buscarPorId(OrganizacaoId organizacaoId) {
        Objects.requireNonNull(organizacaoId, "O identificador da organização é obrigatório");
        return Optional.ofNullable(organizacoes.get(organizacaoId));
    }
}
