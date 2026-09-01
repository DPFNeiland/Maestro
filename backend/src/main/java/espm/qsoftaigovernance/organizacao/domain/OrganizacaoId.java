package espm.qsoftaigovernance.organizacao.domain;

import java.util.Objects;
import java.util.UUID;

/** Identificador forte que evita o uso de UUIDs sem contexto no domínio. */
public record OrganizacaoId(UUID valor) {

    public OrganizacaoId {
        Objects.requireNonNull(valor, "O identificador da organização é obrigatório");
    }
}
