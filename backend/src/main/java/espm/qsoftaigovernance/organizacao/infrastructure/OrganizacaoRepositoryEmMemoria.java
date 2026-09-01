package espm.qsoftaigovernance.organizacao.infrastructure;

import espm.qsoftaigovernance.organizacao.application.spi.OrganizacaoRepository;
import espm.qsoftaigovernance.organizacao.domain.Organizacao;
import espm.qsoftaigovernance.organizacao.domain.OrganizacaoId;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Adaptador mínimo usado para validar a inversão de dependência da estrutura. */
public final class OrganizacaoRepositoryEmMemoria implements OrganizacaoRepository {

    private final Map<OrganizacaoId, Organizacao> organizacoes;

    public OrganizacaoRepositoryEmMemoria(Collection<Organizacao> organizacoes) {
        if (organizacoes == null) {
            throw new IllegalArgumentException("A coleção de organizações é obrigatória");
        }

        var indice = new HashMap<OrganizacaoId, Organizacao>();
        organizacoes.forEach(organizacao -> {
            if (organizacao == null) {
                throw new IllegalArgumentException("A organização não pode ser nula");
            }
            if (indice.putIfAbsent(organizacao.id(), organizacao) != null) {
                throw new IllegalArgumentException(
                        "Já existe uma organização com o identificador " + organizacao.id().valor()
                );
            }
        });
        this.organizacoes = Map.copyOf(indice);
    }

    @Override
    public Optional<Organizacao> buscarPorId(OrganizacaoId organizacaoId) {
        if (organizacaoId == null) {
            throw new IllegalArgumentException("O identificador da organização é obrigatório");
        }
        return Optional.ofNullable(organizacoes.get(organizacaoId));
    }
}
