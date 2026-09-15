package espm.qsoftaigovernance.organizacao;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Executa os mesmos cenários HTTP e de persistência da SUI-329 no PostgreSQL real. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "server.address=127.0.0.1",
        "auth.bootstrap-admin.email=admin.sui329@example.com",
        "auth.bootstrap-admin.password=senha-global-segura"
})
@ActiveProfiles(value = "postgresql-schema", inheritProfiles = false)
class CadastroOrganizacionalPostgreSqlIT extends CadastroOrganizacionalIntegridadeTests {
}
