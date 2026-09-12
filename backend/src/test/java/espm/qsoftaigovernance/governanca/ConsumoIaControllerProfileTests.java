package espm.qsoftaigovernance.governanca;

import espm.qsoftaigovernance.governanca.application.RegistrarConsumoIaUseCase;
import espm.qsoftaigovernance.governanca.application.ConsultarConsumoIaUseCase;
import espm.qsoftaigovernance.governanca.interfaces.ConsumoIaController;
import espm.qsoftaigovernance.governanca.interfaces.ConsumoIaExceptionHandler;
import espm.qsoftaigovernance.governanca.interfaces.HttpExceptionHandler;
import espm.qsoftaigovernance.identidade.application.EscopoEmpresaUseCase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class ConsumoIaControllerProfileTests {

    @ParameterizedTest
    @ValueSource(strings = {"dev", "test", "prod", "homolog"})
    void registraEndpointSomenteNosPerfisLocais(String perfil) {
        try (var contexto = new AnnotationConfigApplicationContext()) {
            contexto.getEnvironment().setActiveProfiles(perfil);
            contexto.registerBean(RegistrarConsumoIaUseCase.class, () -> comando -> {
                throw new UnsupportedOperationException("Este teste verifica apenas o registro do controller");
            });
            contexto.register(ConsumoIaController.class, ConsumoIaExceptionHandler.class, HttpExceptionHandler.class);
            contexto.registerBean(ConsultarConsumoIaUseCase.class, () -> mock(ConsultarConsumoIaUseCase.class));
            contexto.registerBean(EscopoEmpresaUseCase.class, () -> empresaId -> {
            });
            contexto.refresh();
            assertThat(contexto.getBeansOfType(ConsumoIaController.class))
                    .hasSize(perfil.equals("dev") || perfil.equals("test") ? 1 : 0);
            assertThat(contexto.getBeansOfType(ConsumoIaExceptionHandler.class))
                    .hasSize(perfil.equals("dev") || perfil.equals("test") ? 1 : 0);
            assertThat(contexto.getBeansOfType(HttpExceptionHandler.class)).hasSize(1);
        }
    }
}
