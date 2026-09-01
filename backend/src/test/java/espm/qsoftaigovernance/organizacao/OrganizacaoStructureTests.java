package espm.qsoftaigovernance.organizacao;

import espm.qsoftaigovernance.organizacao.application.internal.ConsultarOrganizacaoService;
import espm.qsoftaigovernance.organizacao.domain.Organizacao;
import espm.qsoftaigovernance.organizacao.domain.OrganizacaoId;
import espm.qsoftaigovernance.organizacao.infrastructure.OrganizacaoRepositoryEmMemoria;
import espm.qsoftaigovernance.organizacao.interfaces.OrganizacaoQueryHandler;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class OrganizacaoStructureTests {

    @Test
    void consultaOrganizacaoAtravesDasAbstracoesDasCamadas() {
        var id = UUID.fromString("d3ce2f2e-72fb-4dbd-9b76-2cda38169aa4");
        var organizacao = new Organizacao(new OrganizacaoId(id), "  QSOFT  ");
        var repository = new OrganizacaoRepositoryEmMemoria(List.of(organizacao));
        var useCase = new ConsultarOrganizacaoService(repository);
        var handler = new OrganizacaoQueryHandler(useCase);

        var resultado = handler.consultar(id);

        assertThat(resultado).isPresent();
        assertThat(resultado.orElseThrow().id()).isEqualTo(id);
        assertThat(resultado.orElseThrow().nome()).isEqualTo("QSOFT");
    }

    @Test
    void rejeitaOrganizacaoSemNome() {
        var id = new OrganizacaoId(UUID.randomUUID());

        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Organizacao(id, "   "))
                .withMessage("O nome da organização não pode ser vazio");
    }
}
