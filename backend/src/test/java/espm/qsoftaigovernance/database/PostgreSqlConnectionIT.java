package espm.qsoftaigovernance.database;

import espm.qsoftaigovernance.organizacao.infrastructure.persistence.EmpresaJpaEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("dev")
@Transactional
class PostgreSqlConnectionIT {

    @Autowired
    private DataSource dataSource;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void conectaPersisteEConsultaUmaEmpresaComJpa() throws SQLException {
        try (var connection = dataSource.getConnection()) {
            assertThat(connection.getMetaData().getDatabaseProductName())
                    .isEqualTo("PostgreSQL");
        }

        var empresaId = "SMOKE-" + UUID.randomUUID();
        var empresa = new EmpresaJpaEntity(
                empresaId,
                "Empresa Smoke Test",
                "Tecnologia",
                "Pequena",
                10
        );

        entityManager.persist(empresa);
        entityManager.flush();
        entityManager.clear();

        var empresaConsultada = entityManager.find(EmpresaJpaEntity.class, empresaId);

        assertThat(empresaConsultada).isNotNull();
        assertThat(empresaConsultada.getNome()).isEqualTo("Empresa Smoke Test");
        assertThat(empresaConsultada.getQuantidadeColaboradores()).isEqualTo(10);
    }
}
