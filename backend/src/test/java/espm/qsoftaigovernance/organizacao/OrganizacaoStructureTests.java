package espm.qsoftaigovernance.organizacao;

import espm.qsoftaigovernance.organizacao.application.internal.ConsultarOrganizacaoService;
import espm.qsoftaigovernance.organizacao.domain.Organizacao;
import espm.qsoftaigovernance.organizacao.domain.OrganizacaoId;
import espm.qsoftaigovernance.organizacao.infrastructure.OrganizacaoRepositoryEmMemoria;
import espm.qsoftaigovernance.organizacao.interfaces.OrganizacaoQueryHandler;
import org.junit.jupiter.api.Test;

import java.util.Collections;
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

    @Test
    void retornaVazioQuandoOrganizacaoNaoExiste() {
        var repository = new OrganizacaoRepositoryEmMemoria(List.of());
        var useCase = new ConsultarOrganizacaoService(repository);
        var handler = new OrganizacaoQueryHandler(useCase);

        assertThat(handler.consultar(UUID.randomUUID())).isEmpty();
    }

    @Test
    void rejeitaIdentificadorNulo() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new OrganizacaoId(null))
                .withMessage("O identificador da organização é obrigatório");

        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Organizacao(null, "QSOFT"))
                .withMessage("O identificador da organização é obrigatório");
    }

    @Test
    void rejeitaNomeNulo() {
        var id = new OrganizacaoId(UUID.randomUUID());

        assertThatIllegalArgumentException()
                .isThrownBy(() -> new Organizacao(id, null))
                .withMessage("O nome da organização é obrigatório");
    }

    @Test
    void rejeitaConsultaSemIdentificador() {
        var repository = new OrganizacaoRepositoryEmMemoria(List.of());
        var handler = new OrganizacaoQueryHandler(new ConsultarOrganizacaoService(repository));

        assertThatIllegalArgumentException()
                .isThrownBy(() -> handler.consultar(null))
                .withMessage("O identificador da organização é obrigatório");
    }

    @Test
    void rejeitaColecaoOuOrganizacaoNulaNoRepositorio() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new OrganizacaoRepositoryEmMemoria(null))
                .withMessage("A coleção de organizações é obrigatória");

        assertThatIllegalArgumentException()
                .isThrownBy(() -> new OrganizacaoRepositoryEmMemoria(Collections.singletonList(null)))
                .withMessage("A organização não pode ser nula");
    }

    @Test
    void rejeitaOrganizacoesComIdentificadorDuplicado() {
        var id = new OrganizacaoId(UUID.randomUUID());
        var primeira = new Organizacao(id, "QSOFT");
        var segunda = new Organizacao(id, "QSOFT Brasil");

        assertThatIllegalArgumentException()
                .isThrownBy(() -> new OrganizacaoRepositoryEmMemoria(List.of(primeira, segunda)))
                .withMessage("Já existe uma organização com o identificador " + id.valor());
    }
}
