package espm.qsoftaigovernance.database;

import espm.qsoftaigovernance.identidade.infrastructure.persistence.RefreshTokenJpaEntity;
import espm.qsoftaigovernance.identidade.infrastructure.persistence.UsuarioAutenticacaoJpaEntity;
import espm.qsoftaigovernance.identidade.infrastructure.persistence.EventoAutenticacaoJpaEntity;
import espm.qsoftaigovernance.governanca.infrastructure.persistence.DepartamentoFerramentaAprovadaJpaEntity;
import espm.qsoftaigovernance.governanca.infrastructure.persistence.EventoSegurancaJpaEntity;
import espm.qsoftaigovernance.governanca.infrastructure.persistence.FaturamentoIaJpaEntity;
import espm.qsoftaigovernance.governanca.infrastructure.persistence.FerramentaIaAprovadaJpaEntity;
import espm.qsoftaigovernance.governanca.infrastructure.persistence.FerramentaIaJpaEntity;
import espm.qsoftaigovernance.governanca.infrastructure.persistence.LicencaIaJpaEntity;
import espm.qsoftaigovernance.governanca.infrastructure.persistence.ModeloIaJpaEntity;
import espm.qsoftaigovernance.governanca.infrastructure.persistence.OrcamentoIaJpaEntity;
import espm.qsoftaigovernance.governanca.infrastructure.persistence.RegistroUsoIaJpaEntity;
import espm.qsoftaigovernance.gatewayia.infrastructure.persistence.MetadadoUsoIaJpaEntity;
import espm.qsoftaigovernance.metricas.infrastructure.persistence.BuildJpaEntity;
import espm.qsoftaigovernance.metricas.infrastructure.persistence.DeploymentJpaEntity;
import espm.qsoftaigovernance.metricas.infrastructure.persistence.IssueJpaEntity;
import espm.qsoftaigovernance.metricas.infrastructure.persistence.PullRequestJpaEntity;
import espm.qsoftaigovernance.metricas.infrastructure.persistence.TreinamentoJpaEntity;
import espm.qsoftaigovernance.organizacao.infrastructure.persistence.ColaboradorJpaEntity;
import espm.qsoftaigovernance.organizacao.infrastructure.persistence.CargoJpaEntity;
import espm.qsoftaigovernance.organizacao.infrastructure.persistence.DepartamentoJpaEntity;
import espm.qsoftaigovernance.organizacao.infrastructure.persistence.EmpresaJpaEntity;
import espm.qsoftaigovernance.organizacao.infrastructure.persistence.ProjetoJpaEntity;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
class JpaMappingTests {

    private static final Set<Class<?>> ENTIDADES_ESPERADAS = Set.of(
            EmpresaJpaEntity.class,
            DepartamentoJpaEntity.class,
            CargoJpaEntity.class,
            ColaboradorJpaEntity.class,
            ProjetoJpaEntity.class,
            FerramentaIaJpaEntity.class,
            ModeloIaJpaEntity.class,
            FerramentaIaAprovadaJpaEntity.class,
            DepartamentoFerramentaAprovadaJpaEntity.class,
            LicencaIaJpaEntity.class,
            OrcamentoIaJpaEntity.class,
            FaturamentoIaJpaEntity.class,
            RegistroUsoIaJpaEntity.class,
            EventoSegurancaJpaEntity.class,
            BuildJpaEntity.class,
            DeploymentJpaEntity.class,
            IssueJpaEntity.class,
            PullRequestJpaEntity.class,
            TreinamentoJpaEntity.class,
            UsuarioAutenticacaoJpaEntity.class,
            RefreshTokenJpaEntity.class,
            EventoAutenticacaoJpaEntity.class,
            MetadadoUsoIaJpaEntity.class
    );

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void registraTodasAsEntidadesDoMvpNoMetamodeloJpa() {
        Set<Class<?>> entidadesMapeadas = entityManagerFactory.getMetamodel()
                .getEntities()
                .stream()
                .map(entidade -> (Class<?>) entidade.getJavaType())
                .collect(Collectors.toSet());

        assertThat(entidadesMapeadas)
                .containsExactlyInAnyOrderElementsOf(ENTIDADES_ESPERADAS);
    }

    @Test
    void mantemEntidadesJpaNaCamadaDeInfraestruturaDosModulos() {
        assertThat(ENTIDADES_ESPERADAS)
                .allSatisfy(tipo -> assertThat(tipo.getPackageName())
                        .contains(".infrastructure.persistence"));
    }
}
