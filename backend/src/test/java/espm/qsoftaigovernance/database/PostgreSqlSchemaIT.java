package espm.qsoftaigovernance.database;

import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("postgresql-schema")
class PostgreSqlSchemaIT {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void aplicaMigrationEValidaEsquemaFisicoNoPostgreSql() throws SQLException {
        try (var connection = dataSource.getConnection()) {
            assertThat(connection.getMetaData().getDatabaseProductName())
                    .isEqualTo("PostgreSQL");
        }

        var tabelasDoMvp = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.tables
                WHERE table_schema = 'public'
                  AND table_type = 'BASE TABLE'
                  AND table_name <> 'flyway_schema_history'
                """, Integer.class);

        var chavesEstrangeiras = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.table_constraints
                WHERE constraint_schema = 'public'
                  AND constraint_type = 'FOREIGN KEY'
                """, Integer.class);

        var migrationsAplicadas = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM flyway_schema_history
                WHERE version IN ('1', '2', '3', '4', '5', '6', '7', '8', '9', '10')
                  AND success = TRUE
                """, Integer.class);

        var colunasOpcionais = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.columns
                WHERE table_schema = 'public'
                  AND is_nullable = 'YES'
                  AND (table_name, column_name) IN (
                      ('employees', 'cost_center'),
                      ('employees', 'job_role_id'),
                      ('ai_usage_logs', 'latency_ms'),
                      ('ai_usage_logs', 'cost_center'),
                      ('pull_requests', 'review_count')
                  )
                """, Integer.class);

        assertThat(tabelasDoMvp).isEqualTo(25);
        assertThat(chavesEstrangeiras).isGreaterThanOrEqualTo(20);
        assertThat(migrationsAplicadas).isEqualTo(10);
        assertThat(colunasOpcionais).isEqualTo(5);
        assertThat(entityManagerFactory.getMetamodel().getEntities()).hasSize(23);
    }

    @Test
    @Transactional
    void rejeitaRestricaoDeQuantidadeNegativa() {
        assertThatThrownBy(() -> jdbcTemplate.update("""
                INSERT INTO companies (
                    company_id, company_name, industry, company_size, employee_count
                ) VALUES ('T21-INVALID', 'Empresa Inválida', 'Tecnologia', 'Pequena', -1)
                """))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @Transactional
    void rejeitaDepartamentoDeOutraEmpresa() {
        jdbcTemplate.update("""
                INSERT INTO companies (
                    company_id, company_name, industry, company_size, employee_count
                ) VALUES ('T21-A', 'Empresa A', 'Tecnologia', 'Pequena', 1)
                """);
        jdbcTemplate.update("""
                INSERT INTO companies (
                    company_id, company_name, industry, company_size, employee_count
                ) VALUES ('T21-B', 'Empresa B', 'Tecnologia', 'Pequena', 1)
                """);
        jdbcTemplate.update("""
                INSERT INTO departments (department_id, company_id, department_name)
                VALUES ('T21-B-D01', 'T21-B', 'Engenharia')
                """);

        assertThatThrownBy(() -> jdbcTemplate.update("""
                INSERT INTO employees (
                    employee_id,
                    company_id,
                    department_id,
                    job_role,
                    seniority,
                    hire_date,
                    cost_center,
                    active
                ) VALUES (
                    'T21-A-E01',
                    'T21-A',
                    'T21-B-D01',
                    'Pessoa Desenvolvedora',
                    'Pleno',
                    DATE '2026-01-01',
                    'CC-T21-A',
                    TRUE
                )
                """))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
