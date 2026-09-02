package espm.qsoftaigovernance.governanca;

import espm.qsoftaigovernance.governanca.application.ConsultarConsumoIaUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** Mesmo contrato HTTP contra H2 e PostgreSQL, sem transação envolvendo o teste. */
abstract class ConsumoIaEndpointContract {

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10)).build();

    @Value("${local.server.port}")
    private int porta;

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @Autowired
    private JsonMapper json;

    @Autowired
    private ConsultarConsumoIaUseCase consultarConsumo;

    private String prefixo;

    @BeforeEach
    void prepararReferencias() {
        prefixo = "HTTP-" + UUID.randomUUID().toString().substring(0, 12);
        for (var grupo : new String[]{"A", "B"}) {
            jdbcTemplate.update("""
                    INSERT INTO companies (company_id, company_name, industry, company_size, employee_count)
                    VALUES (?, ?, 'Tecnologia', 'Pequena', 1)
                    """, id("C" + grupo), id("Empresa" + grupo));
            jdbcTemplate.update("""
                    INSERT INTO departments (department_id, company_id, department_name)
                    VALUES (?, ?, 'Engenharia')
                    """, id("D" + grupo), id("C" + grupo));
            jdbcTemplate.update("""
                    INSERT INTO employees (employee_id, company_id, department_id, job_role, seniority,
                                           hire_date, cost_center, active)
                    VALUES (?, ?, ?, 'Desenvolvedor', 'Pleno', DATE '2026-01-01', NULL, TRUE)
                    """, id("E" + grupo), id("C" + grupo), id("D" + grupo));
            jdbcTemplate.update("""
                    INSERT INTO projects (project_id, company_id, project_name, project_type, start_date, status)
                    VALUES (?, ?, 'Projeto HTTP', 'Software', DATE '2026-01-01', 'Ativo')
                    """, id("P" + grupo), id("C" + grupo));
            jdbcTemplate.update("""
                    INSERT INTO ai_tools (ai_tool_id, tool_name, provider, tool_category, licensing_type)
                    VALUES (?, ?, 'Provedor HTTP', 'Assistente', 'Consumo (Pay-as-you-go)')
                    """, id("T" + grupo), id("Ferramenta" + grupo));
            jdbcTemplate.update("""
                    INSERT INTO ai_models (model_id, ai_tool_id, model_name, model_family)
                    VALUES (?, ?, 'Modelo HTTP', 'Família HTTP')
                    """, id("M" + grupo), id("T" + grupo));
        }
    }

    @AfterEach
    void removerSomenteOsDadosDoTeste() {
        // Inclui eventuais IDs alterados por uma regressão de validação, só da empresa deste teste.
        jdbcTemplate.update("DELETE FROM ai_usage_logs WHERE company_id = ?", id("CA"));
        for (var grupo : new String[]{"A", "B"}) {
            jdbcTemplate.update("DELETE FROM ai_models WHERE model_id = ?", id("M" + grupo));
            jdbcTemplate.update("DELETE FROM ai_tools WHERE ai_tool_id = ?", id("T" + grupo));
            jdbcTemplate.update("DELETE FROM projects WHERE project_id = ?", id("P" + grupo));
            jdbcTemplate.update("DELETE FROM employees WHERE employee_id = ?", id("E" + grupo));
            jdbcTemplate.update("DELETE FROM departments WHERE department_id = ?", id("D" + grupo));
            jdbcTemplate.update("DELETE FROM companies WHERE company_id = ?", id("C" + grupo));
        }
    }

    @Test
    void criaConsumoEConfirmaCommitSemPerdaDePrecisao() throws Exception {
        var payload = payloadValido()
                .put("aplicacao", "  Extensão VSCode  ")
                .put("tokensEntrada", Long.MAX_VALUE)
                .put("tokensSaida", 9_007_199_254_740_993L)
                .put("quantidadeRequisicoes", Integer.MAX_VALUE)
                .put("latenciaMs", new BigDecimal("999999999.999"));

        var resposta = post(payload);
        assertThat(resposta.statusCode()).isEqualTo(201);
        assertThat(resposta.headers().firstValue("Content-Type").orElseThrow()).contains("application/json");
        var corpo = json.readTree(resposta.body());
        assertThat(corpo.get("id").asString()).isEqualTo(id("U"));
        assertThat(corpo.get("aplicacao").asString()).isEqualTo("Extensão VSCode");
        assertThat(corpo.get("tokensEntrada").longValue()).isEqualTo(Long.MAX_VALUE);
        assertThat(corpo.get("tokensSaida").longValue()).isEqualTo(9_007_199_254_740_993L);
        assertThat(corpo.get("ocorridoEm").asString()).isEqualTo("2026-09-02T10:15:00");
        assertThat(quantidadeGravada()).isOne();
        var registro = jdbcTemplate.queryForMap("SELECT * FROM ai_usage_logs WHERE usage_id = ?", id("U"));
        assertThat(registro.get("input_tokens")).isEqualTo(Long.MAX_VALUE);
        assertThat((BigDecimal) registro.get("latency_ms")).isEqualByComparingTo("999999999.999");
        assertThat(registro.get("project_id")).isEqualTo(id("PA"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"success", "error", "rate_limited", "timeout"})
    void aceitaStatusConhecidosZerosEOpcionaisAusentes(String status) throws Exception {
        var payload = payloadValido().put("status", "  " + status.toUpperCase(java.util.Locale.ROOT) + "  ")
                .put("quantidadeRequisicoes", 0).put("tokensEntrada", 0).put("tokensSaida", 0);
        payload.remove("latenciaMs");
        payload.remove("projetoId");
        payload.remove("centroCusto");
        var resposta = post(payload);
        assertThat(resposta.statusCode()).isEqualTo(201);
        var corpo = json.readTree(resposta.body());
        assertThat(corpo.get("status").asString()).isEqualTo(status);
        assertThat(corpo.get("latenciaMs").isNull()).isTrue();
        var registro = jdbcTemplate.queryForMap("SELECT * FROM ai_usage_logs WHERE usage_id = ?", id("U"));
        assertThat(registro.get("latency_ms")).isNull();
        assertThat(registro.get("project_id")).isNull();
        assertThat(registro.get("cost_center")).isNull();
    }

    @Test
    void aceitaOpcionaisNulos() throws Exception {
        var payload = payloadValido().putNull("latenciaMs").putNull("projetoId").putNull("centroCusto");
        assertThat(post(payload).statusCode()).isEqualTo(201);
        assertThat(quantidadeGravada()).isOne();
    }

    @ParameterizedTest
    @ValueSource(strings = {"id", "ocorridoEm", "colaboradorId", "empresaId", "departamentoId",
            "ferramentaId", "modeloId", "aplicacao", "quantidadeRequisicoes", "tokensEntrada", "tokensSaida", "status"})
    void rejeitaCampoObrigatorioAusenteOuNulo(String campo) throws Exception {
        var payload = payloadValido();
        payload.remove(campo);
        var resposta = post(payload);
        assertErro(resposta, 400);
        var erroCampo = json.readTree(resposta.body()).get("erros").get(0);
        assertThat(erroCampo.get("campo").asString()).isEqualTo(campo);
        assertThat(erroCampo.get("mensagem").asString()).isEqualTo("Campo obrigatório; não pode ser nulo ou vazio.");
        payload.putNull(campo);
        assertErro(post(payload), 400);
        assertThat(quantidadeGravada()).isZero();
    }

    @ParameterizedTest
    @MethodSource("valoresInvalidos")
    void rejeitaValoresInvalidosSemGravar(String campo, String valorJson) throws Exception {
        var payload = payloadValido();
        payload.set(campo, json.readTree(valorJson));
        assertErro(post(payload), 400);
        assertThat(quantidadeGravada()).isZero();
    }

    static Stream<Arguments> valoresInvalidos() {
        return Stream.of(
                Arguments.of("id", "\"   \""),
                Arguments.of("empresaId", "\" \""),
                Arguments.of("aplicacao", "\" \""),
                Arguments.of("aplicacao", "\"" + "a".repeat(151) + "\""),
                Arguments.of("id", "\"" + "a".repeat(65) + "\""),
                Arguments.of("centroCusto", "\"" + "a".repeat(101) + "\""),
                Arguments.of("status", "\"SEGREDO-NAO-DEVE-APARECER\""),
                Arguments.of("ocorridoEm", "\"2026-02-30T10:15:00\""),
                Arguments.of("ocorridoEm", "\"2026-09-02T10:15:00Z\""),
                Arguments.of("ocorridoEm", "\"2026-09-02T10:15:00.123456789\""),
                Arguments.of("quantidadeRequisicoes", "-1"),
                Arguments.of("quantidadeRequisicoes", "2147483648"),
                Arguments.of("quantidadeRequisicoes", "1.5"),
                Arguments.of("tokensEntrada", "-1"),
                Arguments.of("tokensSaida", "-1"),
                Arguments.of("tokensEntrada", "9223372036854775808"),
                Arguments.of("tokensSaida", "9223372036854775808"),
                Arguments.of("tokensEntrada", "1.5"),
                Arguments.of("tokensSaida", "1.5"),
                Arguments.of("tokensEntrada", "\"123\""),
                Arguments.of("empresaId", "123"),
                Arguments.of("empresaId", "1.5"),
                Arguments.of("empresaId", "true"),
                Arguments.of("latenciaMs", "-1"),
                Arguments.of("latenciaMs", "0.0001"),
                Arguments.of("latenciaMs", "1000000000")
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"1e10000", "1e-10000", "1e100000000", "1e-100000000"})
    void rejeitaExpoentesExtremosRecebidosEmJsonSemGravar(String numero) throws Exception {
        var payload = payloadValido();
        payload.remove("latenciaMs");
        var corpo = json.writeValueAsString(payload);
        // Mantém o número bruto, sem convertê-lo antes para double no próprio teste.
        corpo = corpo.substring(0, corpo.length() - 1) + ",\"latenciaMs\":" + numero + "}";
        var resposta = enviar(corpo, "application/json", "application/json");
        assertErro(resposta, 400);
        assertThat(json.readTree(resposta.body()).get("codigo").asString()).isEqualTo("CONSUMO_INVALIDO");
        assertThat(quantidadeGravada()).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"id", "colaboradorId", "empresaId", "departamentoId", "ferramentaId",
            "modeloId", "aplicacao", "status", "projetoId", "centroCusto"})
    void rejeitaNulEUnicodeMalformadoEmTodosOsTextos(String campo) throws Exception {
        var payload = payloadValido();
        var original = payload.get(campo).asString();
        payload.put(campo, "__TEXTO_REVIEW__");
        var corpo = json.writeValueAsString(payload);
        // Escapes JSON brutos: o cliente de teste não pode substituir o surrogate antes do envio.
        for (var textoJson : java.util.List.of("\\u0000" + original, original + "\\u0000", "VS\\u0000Code",
                "\\u0000", "VS\\uD800Code", "VS\\uDC00Code", original + "\\uD800",
                "\\uD800\\uD800", "\\uDC00\\uD800")) {
            var resposta = enviar(corpo.replace("__TEXTO_REVIEW__", textoJson), "application/json", "application/json");
            assertErro(resposta, 400);
            assertThat(json.readTree(resposta.body()).get("codigo").asString()).isEqualTo("CONSUMO_INVALIDO");
            assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM ai_usage_logs WHERE company_id = ?",
                    Integer.class, id("CA"))).isZero();
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"-9999-01-01T10:15:00", "+999999999-01-01T10:15:00",
            "0000-12-31T23:59:59", "+10000-01-01T00:00:00"})
    void rejeitaDatasForaDoContratoSemGravar(String data) throws Exception {
        var resposta = post(payloadValido().put("ocorridoEm", data));
        assertErro(resposta, 400);
        assertThat(json.readTree(resposta.body()).get("codigo").asString()).isEqualTo("CONSUMO_INVALIDO");
        assertThat(quantidadeGravada()).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"0001-01-01T00:00:00", "9999-12-31T23:59:59", "2030-01-01T12:00:00",
            "1500-03-01T12:00:00", "2018-11-04T00:30:00"})
    void persisteDatasValidasIncluindoLimitesEFuturo(String data) throws Exception {
        var resposta = post(payloadValido().put("ocorridoEm", data));
        assertThat(resposta.statusCode()).isEqualTo(201);
        assertThat(json.readTree(resposta.body()).get("ocorridoEm").asString()).isEqualTo(data);
        assertThat(jdbcTemplate.queryForObject("SELECT occurred_at FROM ai_usage_logs WHERE usage_id = ?",
                java.time.LocalDateTime.class, id("U"))).isEqualTo(java.time.LocalDateTime.parse(data));
        assertThat(consultarConsumo.consultarPorId(id("CA"), id("U")).orElseThrow().ocorridoEm())
                .isEqualTo(java.time.LocalDateTime.parse(data));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Extensão ação", "VSCode \uD83D\uDE80", "ação e\u0301 \uD83D\uDC69\u200D\uD83D\uDCBB"})
    void preservaUnicodeValidoNaRespostaENoBanco(String texto) throws Exception {
        var resposta = post(payloadValido().put("aplicacao", texto).put("centroCusto", texto));
        assertThat(resposta.statusCode()).isEqualTo(201);
        var corpo = json.readTree(resposta.body());
        assertThat(corpo.get("aplicacao").asString()).isEqualTo(texto);
        assertThat(corpo.get("centroCusto").asString()).isEqualTo(texto);
        var registro = jdbcTemplate.queryForMap("SELECT application, cost_center FROM ai_usage_logs WHERE usage_id = ?",
                id("U"));
        assertThat(registro.get("application")).isEqualTo(texto);
        assertThat(registro.get("cost_center")).isEqualTo(texto);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{", "null", "[]", "{} {}"})
    void rejeitaCorpoAusenteOuMalformado(String corpo) throws Exception {
        assertErro(enviar(corpo, "application/json", "application/json"), 400);
        assertThat(quantidadeGravada()).isZero();
    }

    @Test
    void rejeitaCampoDesconhecidoSemEcoarConteudoSensivel() throws Exception {
        var payload = payloadValido().put("prompt", "SEGREDO-NAO-DEVE-APARECER");
        assertErro(post(payload), 400);
        assertThat(quantidadeGravada()).isZero();
    }

    @Test
    void rejeitaTipoDeConteudoOuAcceptIncompativelAntesDeGravar() throws Exception {
        assertErro(enviar(json.writeValueAsString(payloadValido()), "text/plain", "application/json"), 415);
        assertThat(enviar(json.writeValueAsString(payloadValido()), "application/json", "text/plain")
                .statusCode()).isEqualTo(406);
        assertThat(quantidadeGravada()).isZero();
    }

    @Test
    void duplicidadeRetorna409ENaoAtualizaRegistroAnterior() throws Exception {
        var payload = payloadValido();
        assertThat(post(payload).statusCode()).isEqualTo(201);
        var resposta = post(payload.put("tokensEntrada", 9999));
        assertErro(resposta, 409);
        assertThat(json.readTree(resposta.body()).get("codigo").asString()).isEqualTo("CONSUMO_DUPLICADO");
        assertThat(quantidadeGravada()).isOne();
        assertThat(jdbcTemplate.queryForObject("SELECT input_tokens FROM ai_usage_logs WHERE usage_id = ?",
                Long.class, id("U"))).isEqualTo(120L);
    }

    @Test
    void duasGravacoesSimultaneasCriamSomenteUmRegistro() throws Exception {
        var payload = payloadValido();
        var prontas = new CountDownLatch(2);
        var iniciar = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            Callable<HttpResponse<String>> gravar = () -> {
                prontas.countDown();
                if (!iniciar.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("As requisições não foram liberadas a tempo");
                }
                return post(payload);
            };
            var primeira = executor.submit(gravar);
            var segunda = executor.submit(gravar);
            try {
                assertThat(prontas.await(5, TimeUnit.SECONDS)).isTrue();
            } finally {
                iniciar.countDown();
            }
            var resposta1 = primeira.get(15, TimeUnit.SECONDS);
            var resposta2 = segunda.get(15, TimeUnit.SECONDS);
            assertThat(java.util.List.of(resposta1.statusCode(), resposta2.statusCode()))
                    .containsExactlyInAnyOrder(201, 409);
            assertErro(resposta1.statusCode() == 409 ? resposta1 : resposta2, 409);
        }
        assertThat(quantidadeGravada()).isOne();
        assertThat(jdbcTemplate.queryForObject("SELECT input_tokens FROM ai_usage_logs WHERE usage_id = ?",
                Long.class, id("U"))).isEqualTo(120L);
    }

    @ParameterizedTest
    @ValueSource(strings = {"empresaId", "colaboradorId", "departamentoId", "ferramentaId", "modeloId", "projetoId"})
    void referenciaInexistenteRetorna422ComRollback(String campo) throws Exception {
        assertErro(post(payloadValido().put(campo, id("INEXISTENTE"))), 422);
        assertThat(quantidadeGravada()).isZero();
    }

    @ParameterizedTest
    @MethodSource("referenciasIncompativeis")
    void referenciaExistenteMasIncompativelRetorna422(String campo, String sufixo) throws Exception {
        assertErro(post(payloadValido().put(campo, id(sufixo))), 422);
        assertThat(quantidadeGravada()).isZero();
    }

    static Stream<Arguments> referenciasIncompativeis() {
        return Stream.of(
                Arguments.of("colaboradorId", "EB"),
                Arguments.of("departamentoId", "DB"),
                Arguments.of("projetoId", "PB"),
                Arguments.of("modeloId", "MB")
        );
    }

    private ObjectNode payloadValido() {
        return json.createObjectNode()
                .put("id", id("U")).put("ocorridoEm", "2026-09-02T10:15:00")
                .put("colaboradorId", id("EA")).put("empresaId", id("CA"))
                .put("departamentoId", id("DA")).put("ferramentaId", id("TA"))
                .put("modeloId", id("MA")).put("aplicacao", "Extensão VSCode")
                .put("quantidadeRequisicoes", 1).put("tokensEntrada", 120).put("tokensSaida", 80)
                .put("latenciaMs", new BigDecimal("250.125")).put("status", "success")
                .put("projetoId", id("PA")).put("centroCusto", "CC-HTTP");
    }

    private String id(String sufixo) {
        return prefixo + "-" + sufixo;
    }

    private int quantidadeGravada() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM ai_usage_logs WHERE usage_id = ?",
                Integer.class, id("U"));
    }

    private HttpResponse<String> post(ObjectNode payload) throws Exception {
        return enviar(json.writeValueAsString(payload), "application/json", "application/json");
    }

    private HttpResponse<String> enviar(String corpo, String contentType, String accept) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + porta + "/api/v1/consumos-ia"))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", contentType)
                .header("Accept", accept)
                .POST(HttpRequest.BodyPublishers.ofString(corpo)).build();
        return HTTP.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private void assertErro(HttpResponse<String> resposta, int status) {
        assertThat(resposta.statusCode()).withFailMessage("Resposta inesperada: %s", resposta.body()).isEqualTo(status);
        assertThat(resposta.headers().firstValue("Content-Type").orElseThrow()).contains("application/problem+json");
        var corpo = json.readTree(resposta.body());
        assertThat(corpo.get("status").asInt()).isEqualTo(status);
        assertThat(corpo.get("codigo").asString()).isNotBlank();
        assertThat(corpo.get("type").asString()).isEqualTo("about:blank");
        assertThat(corpo.get("instance").asString()).isEqualTo("/api/v1/consumos-ia");
        assertThat(resposta.body()).doesNotContain("ai_usage_logs", "org.hibernate", "INSERT INTO", "stackTrace",
                "SEGREDO-NAO-DEVE-APARECER");
    }
}
