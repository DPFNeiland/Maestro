package espm.qsoftaigovernance.governanca;

import espm.qsoftaigovernance.governanca.application.ConsumoIaDuplicadoException;
import espm.qsoftaigovernance.governanca.application.ReferenciaConsumoIaInvalidaException;
import espm.qsoftaigovernance.governanca.domain.RegistroConsumoIa;
import espm.qsoftaigovernance.governanca.domain.RegistroConsumoIaId;
import espm.qsoftaigovernance.governanca.domain.StatusConsumoIa;
import espm.qsoftaigovernance.governanca.infrastructure.persistence.RegistroConsumoIaRepositoryJpa;
import espm.qsoftaigovernance.governanca.infrastructure.persistence.RegistroUsoIaJpaEntity;
import espm.qsoftaigovernance.governanca.infrastructure.persistence.RegistroUsoIaSpringDataRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

class ConsumoIaRepositoryErrorTests {

    @ParameterizedTest
    @ValueSource(strings = {"23503", "23506"})
    void traduzSomenteViolacoesDeChaveEstrangeira(String sqlState) {
        var causa = falha(sqlState);
        assertThatThrownBy(() -> repositorioComFalha(causa).salvar(registro()))
                .isInstanceOf(ReferenciaConsumoIaInvalidaException.class).hasCause(causa);
    }

    @ParameterizedTest
    @ValueSource(strings = {"23502", "23514", "22001", "08006"})
    void preservaFalhasDeNotNullCheckTamanhoEConexao(String sqlState) {
        var causa = falha(sqlState);
        assertThatThrownBy(() -> repositorioComFalha(causa).salvar(registro())).isSameAs(causa);
    }

    @Test
    void preservaTraducaoDeDuplicidade() {
        assertThatThrownBy(() -> repositorioComFalha(falha("23505")).salvar(registro()))
                .isInstanceOf(ConsumoIaDuplicadoException.class);
    }

    private static PersistenceException falha(String sqlState) {
        return new PersistenceException("Falha simulada", new SQLException("Detalhe interno", sqlState));
    }

    private static RegistroConsumoIaRepositoryJpa repositorioComFalha(PersistenceException falha) {
        var entityManager = mock(EntityManager.class);
        doThrow(falha).when(entityManager).persist(any(RegistroUsoIaJpaEntity.class));
        return new RegistroConsumoIaRepositoryJpa(mock(RegistroUsoIaSpringDataRepository.class), entityManager);
    }

    private static RegistroConsumoIa registro() {
        return new RegistroConsumoIa(new RegistroConsumoIaId("U"), LocalDateTime.of(2026, 9, 2, 10, 0),
                "E", "C", "D", "T", "M", "Teste", 1, 1L, 1L, BigDecimal.ONE,
                StatusConsumoIa.SUCESSO, null, null);
    }
}
