package espm.qsoftaigovernance;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.modulith.core.ApplicationModules;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class QsoftAiGovernanceApplicationTests {

    private static final ApplicationModules MODULES =
            ApplicationModules.of(QsoftAiGovernanceApplication.class);

    @Test
    void contextLoads() {
    }

    @Test
    void verifiesModularStructure() {
        MODULES.verify();
    }

    @Test
    void recognizesExpectedBusinessModules() {
        assertThat(MODULES.stream().map(module -> module.getDisplayName()))
                .containsExactlyInAnyOrder(
                        "Identidade e Acesso",
                        "Organização",
                        "Ingestão de Dados",
                        "Gateway de IA",
                        "Governança e FinOps",
                        "Métricas e Maturidade",
                        "AI Credits",
                        "Dashboards e Relatórios"
                );
    }

}
