package espm.qsoftaigovernance.database;

import jakarta.persistence.EntityManagerFactory;
import espm.qsoftaigovernance.organizacao.application.EstruturaOrganizacionalUseCase;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.flywaydb.core.api.MigrationVersion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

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

    @Value("${spring.datasource.url}")
    private String url;

    @Value("${spring.datasource.username}")
    private String usuario;

    @Value("${spring.datasource.password}")
    private String senha;

    @Test
    void aplicaMigrationEValidaEsquemaFisicoNoPostgreSql() throws SQLException {
        try (var connection = dataSource.getConnection()) {
            assertThat(connection.getMetaData().getDatabaseProductName())
                    .isEqualTo("PostgreSQL");
        }

        var tabelasObrigatorias = jdbcTemplate.query("""
                SELECT table_name
                FROM information_schema.tables
                WHERE table_schema = 'public'
                  AND table_type = 'BASE TABLE'
                  AND table_name IN ('companies', 'departments', 'job_roles', 'employees', 'auth_users',
                      'import_batches', 'import_file_idempotency')
                """, (resultado, linha) -> resultado.getString(1));

        var chavesEstrangeirasObrigatorias = jdbcTemplate.query("""
                SELECT constraint_name
                FROM information_schema.table_constraints
                WHERE constraint_schema = 'public'
                  AND constraint_type = 'FOREIGN KEY'
                  AND constraint_name IN ('fk_employees_company', 'fk_employees_department',
                      'fk_employees_job_role', 'fk_auth_users_employee')
                """, (resultado, linha) -> resultado.getString(1));

        var migrationsAplicadas = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM flyway_schema_history
                WHERE version IN (
                    '1', '2', '3', '4', '5', '6', '7', '8', '9', '10', '11', '12', '13', '14', '15', '16'
                )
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

        assertThat(tabelasObrigatorias).containsExactlyInAnyOrder(
                "companies", "departments", "job_roles", "employees", "auth_users",
                "import_batches", "import_file_idempotency"
        );
        assertThat(chavesEstrangeirasObrigatorias).containsExactlyInAnyOrder(
                "fk_employees_company", "fk_employees_department",
                "fk_employees_job_role", "fk_auth_users_employee"
        );
        assertThat(migrationsAplicadas).isEqualTo(16);
        assertThat(colunasOpcionais).isEqualTo(5);
        assertThat(entityManagerFactory.getMetamodel().getEntities())
                .extracting(entidade -> entidade.getJavaType().getSimpleName())
                .contains("EmpresaJpaEntity", "DepartamentoJpaEntity", "CargoJpaEntity",
                        "ColaboradorJpaEntity", "UsuarioAutenticacaoJpaEntity");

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

        var colunasDaV16 = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.columns
                WHERE table_schema = 'public'
                  AND (table_name, column_name) IN (
                      ('import_batches', 'processing_version'),
                      ('import_batches', 'previous_batch_id'),
                      ('import_batches', 'duplicate_of_batch_id')
                  )
                """, Integer.class);
        var restricoesDaV16 = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.table_constraints
                WHERE constraint_schema = 'public'
                  AND constraint_name IN (
                      'fk_import_batches_previous', 'fk_import_batches_duplicate',
                      'uk_import_batches_previous', 'ck_import_batches_lineage',
                      'uk_import_file_idempotency_batch'
                  )
                """, Integer.class);
        assertThat(colunasDaV16).isEqualTo(3);
        assertThat(restricoesDaV16).isEqualTo(5);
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

    @Test
    void aplicaV11SobreDadosLegadosComEspacosUnicode() {
        var schema = novoSchemaLegado();
        try {
            migrarSchemaLegado(schema, "10");
            var jdbc = jdbcLegado(schema);
            jdbc.update("""
                    INSERT INTO companies (company_id, company_name, industry, company_size, employee_count)
                    VALUES ('LEGACY-C', 'Empresa legado', 'Tecnologia', 'Pequena', 1)
                    """);
            jdbc.update("""
                    INSERT INTO departments (department_id, company_id, department_name)
                    VALUES ('LEGACY-D', 'LEGACY-C', ?)
                    """, "\u2002Engenharia\u2002");
            jdbc.update("""
                    INSERT INTO job_roles (job_role_id, company_id, job_role_name)
                    VALUES ('LEGACY-R', 'LEGACY-C', ?)
                    """, "\u2002Pessoa QA\u2002");

            migrarSchemaLegado(schema, "11");

            assertThat(jdbc.queryForObject(
                    "SELECT department_name_normalized FROM departments WHERE department_id = 'LEGACY-D'",
                    String.class
            )).isEqualTo("engenharia");
            assertThat(jdbc.queryForObject(
                    "SELECT job_role_name_normalized FROM job_roles WHERE job_role_id = 'LEGACY-R'",
                    String.class
            )).isEqualTo("pessoa qa");
            assertThatThrownBy(() -> jdbc.update("""
                    INSERT INTO departments (department_id, company_id, department_name,
                        department_name_normalized)
                    VALUES ('LEGACY-D2', 'LEGACY-C', 'engenharia', 'engenharia')
                    """)).isInstanceOf(DataIntegrityViolationException.class);
            assertThatThrownBy(() -> jdbc.update("""
                    INSERT INTO job_roles (job_role_id, company_id, job_role_name,
                        job_role_name_normalized)
                    VALUES ('LEGACY-R2', 'LEGACY-C', 'PESSOA QA', 'pessoa qa')
                    """)).isInstanceOf(DataIntegrityViolationException.class);
        } finally {
            removerSchemaLegado(schema);
        }
    }

    @Test
    void falhaDeFormaSeguraSeLegadoJaContiverNomesEquivalentes() {
        var schema = novoSchemaLegado();
        try {
            migrarSchemaLegado(schema, "10");
            var jdbc = jdbcLegado(schema);
            jdbc.update("""
                    INSERT INTO companies (company_id, company_name, industry, company_size, employee_count)
                    VALUES ('LEGACY-C', 'Empresa legado', 'Tecnologia', 'Pequena', 1)
                    """);
            jdbc.update("""
                    INSERT INTO departments (department_id, company_id, department_name)
                    VALUES ('LEGACY-D1', 'LEGACY-C', 'Engenharia')
                    """);
            jdbc.update("""
                    INSERT INTO departments (department_id, company_id, department_name)
                    VALUES ('LEGACY-D2', 'LEGACY-C', ?)
                    """, "\u2002ENGENHARIA");

            assertThatThrownBy(() -> migrarSchemaLegado(schema, "11"))
                    .isInstanceOf(FlywayException.class);
            assertThat(jdbc.queryForObject(
                    "SELECT COUNT(*) FROM departments WHERE company_id = 'LEGACY-C'", Integer.class
            )).isEqualTo(2);
            assertThat(jdbc.queryForObject(
                    "SELECT COUNT(*) FROM flyway_schema_history WHERE version = '11' AND success = TRUE",
                    Integer.class
            )).isZero();
            assertThat(jdbcTemplate.queryForObject("""
                    SELECT COUNT(*) FROM information_schema.columns
                    WHERE table_schema = ? AND table_name = 'departments'
                      AND column_name = 'department_name_normalized'
                    """, Integer.class, schema)).isZero();
        } finally {
            removerSchemaLegado(schema);
        }
    }

    private static String novoSchemaLegado() {
        return "sui329_legacy_" + UUID.randomUUID().toString().replace("-", "");
    }

    private JdbcTemplate jdbcLegado(String schema) {
        var separador = url.contains("?") ? "&" : "?";
        var urlDoSchema = url + separador + "currentSchema=" + schema;
        return new JdbcTemplate(new DriverManagerDataSource(urlDoSchema, usuario, senha));
    }

    private void migrarSchemaLegado(String schema, String versaoAlvo) {
        var separador = url.contains("?") ? "&" : "?";
        Flyway.configure()
                .dataSource(url + separador + "currentSchema=" + schema, usuario, senha)
                .schemas(schema)
                .locations("classpath:db/migration")
                .target(MigrationVersion.fromVersion(versaoAlvo))
                .placeholders(Map.of("name_casefold_collation", "COLLATE \"und-x-icu\""))
                .load()
                .migrate();
    }

    private void removerSchemaLegado(String schema) {
        // Nome criado nesta classe com prefixo fixo e UUID; não recebe entrada externa.
        jdbcTemplate.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
    }
}
