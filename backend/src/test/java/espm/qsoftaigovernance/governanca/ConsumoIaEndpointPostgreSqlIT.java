package espm.qsoftaigovernance.governanca;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("dev")
class ConsumoIaEndpointPostgreSqlIT extends ConsumoIaEndpointContract {

    @Test
    void utilizaPostgreSqlReal() {
        assertThat(jdbcTemplate.queryForObject("SELECT version()", String.class)).contains("PostgreSQL");
    }
}
