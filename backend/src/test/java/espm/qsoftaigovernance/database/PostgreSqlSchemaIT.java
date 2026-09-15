package espm.qsoftaigovernance.database;

import jakarta.persistence.EntityManagerFactory;
import espm.qsoftaigovernance.organizacao.application.EstruturaOrganizacionalUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Locale;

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

    @Autowired
    private EstruturaOrganizacionalUseCase estruturaOrganizacional;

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
                WHERE version IN ('1', '2', '3', '4', '5', '6', '7', '8', '9', '10', '11')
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
        assertThat(migrationsAplicadas).isEqualTo(11);
        assertThat(colunasOpcionais).isEqualTo(5);
        assertThat(entityManagerFactory.getMetamodel().getEntities()).hasSize(23);

        var restricoesDaV11 = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.table_constraints
                WHERE constraint_schema = 'public'
                  AND (table_name, constraint_name, constraint_type) IN (
                      ('departments', 'ck_departments_name_normalized', 'CHECK'),
                      ('departments', 'uk_departments_company_name_normalized', 'UNIQUE'),
                      ('job_roles', 'ck_job_roles_name_normalized', 'CHECK'),
                      ('job_roles', 'uk_job_roles_company_name_normalized', 'UNIQUE')
                  )
                """, Integer.class);
        assertThat(restricoesDaV11).isEqualTo(4);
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
                INSERT INTO departments (
                    department_id, company_id, department_name, department_name_normalized
                ) VALUES ('T21-B-D01', 'T21-B', 'Engenharia', 'engenharia')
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

    @Test
    @Transactional
    void rejeitaNomeNormalizadoIncorretoNoPostgreSql() {
        jdbcTemplate.update("""
                INSERT INTO companies (
                    company_id, company_name, industry, company_size, employee_count
                ) VALUES ('T21-NORM-C', 'Empresa normalizacao', 'Tecnologia', 'Pequena', 1)
                """);

        assertThatThrownBy(() -> jdbcTemplate.update("""
                INSERT INTO departments (
                    department_id, company_id, department_name, department_name_normalized
                ) VALUES ('T21-NORM-D', 'T21-NORM-C', 'Engenharia', 'valor-incorreto')
                """)).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @Transactional
    void rejeitaNomeComOutraCapitalizacaoNoPostgreSql() {
        jdbcTemplate.update("""
                INSERT INTO companies (
                    company_id, company_name, industry, company_size, employee_count
                ) VALUES ('T21-DUP-C', 'Empresa duplicidade', 'Tecnologia', 'Pequena', 1)
                """);
        jdbcTemplate.update("""
                INSERT INTO job_roles (
                    job_role_id, company_id, job_role_name, job_role_name_normalized
                ) VALUES ('T21-DUP-R1', 'T21-DUP-C', 'Pessoa QA', 'pessoa qa')
                """);

        assertThatThrownBy(() -> jdbcTemplate.update("""
                INSERT INTO job_roles (
                    job_role_id, company_id, job_role_name, job_role_name_normalized
                ) VALUES ('T21-DUP-R2', 'T21-DUP-C', 'PESSOA QA', 'pessoa qa')
                """)).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @Transactional
    void normalizaNomeUnicodeComoOJavaNoPostgreSql() {
        var nomeDepartamento = "\u0130caro";
        var nomeCargo = "\u0130caro QA";
        var nomeLongo = "\u0130".repeat(150);
        estruturaOrganizacional.cadastrarEmpresa(new EstruturaOrganizacionalUseCase.EmpresaEntrada(
                "T21-UNICODE-C", "Empresa Unicode", "Tecnologia", "Pequena", 1
        ));
        estruturaOrganizacional.cadastrarDepartamento(
                "T21-UNICODE-C", new EstruturaOrganizacionalUseCase.DepartamentoEntrada(
                        "T21-UNICODE-D", nomeDepartamento
                )
        );
        estruturaOrganizacional.cadastrarCargo(
                "T21-UNICODE-C", new EstruturaOrganizacionalUseCase.CargoEntrada(
                        "T21-UNICODE-R", nomeCargo
                )
        );
        estruturaOrganizacional.cadastrarDepartamento(
                "T21-UNICODE-C", new EstruturaOrganizacionalUseCase.DepartamentoEntrada(
                        "T21-UNICODE-D-L", nomeLongo
                )
        );
        estruturaOrganizacional.cadastrarCargo(
                "T21-UNICODE-C", new EstruturaOrganizacionalUseCase.CargoEntrada(
                        "T21-UNICODE-R-L", nomeLongo
                )
        );

        assertThat(jdbcTemplate.queryForObject(
                "SELECT department_name_normalized FROM departments WHERE department_id = ?",
                String.class, "T21-UNICODE-D"
        )).isEqualTo(nomeDepartamento.toLowerCase(Locale.ROOT));
        assertThat(jdbcTemplate.queryForObject(
                "SELECT job_role_name_normalized FROM job_roles WHERE job_role_id = ?",
                String.class, "T21-UNICODE-R"
        )).isEqualTo(nomeCargo.toLowerCase(Locale.ROOT));
        assertThat(jdbcTemplate.queryForObject(
                "SELECT department_name_normalized FROM departments WHERE department_id = ?",
                String.class, "T21-UNICODE-D-L"
        )).isEqualTo(nomeLongo.toLowerCase(Locale.ROOT)).hasSize(300);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT job_role_name_normalized FROM job_roles WHERE job_role_id = ?",
                String.class, "T21-UNICODE-R-L"
        )).isEqualTo(nomeLongo.toLowerCase(Locale.ROOT)).hasSize(300);
    }
}
