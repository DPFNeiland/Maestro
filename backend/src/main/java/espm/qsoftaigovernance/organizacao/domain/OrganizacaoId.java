package espm.qsoftaigovernance.organizacao.domain;

import java.util.UUID;

/** Identificador forte que evita o uso de UUIDs sem contexto no domínio. */
public record OrganizacaoId(UUID valor) {

    public OrganizacaoId {
        if (valor == null) {
            throw new IllegalArgumentException("O identificador da organização é obrigatório");
        }
    }
}
