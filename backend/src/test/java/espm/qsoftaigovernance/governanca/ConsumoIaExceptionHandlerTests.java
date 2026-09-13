package espm.qsoftaigovernance.governanca;

import espm.qsoftaigovernance.governanca.application.ConsumoIaDuplicadoException;
import espm.qsoftaigovernance.governanca.application.ConsultaConsumoIaInvalidaException;
import espm.qsoftaigovernance.governanca.application.ConsultarConsumoIaUseCase;
import espm.qsoftaigovernance.governanca.application.ConsumoIaInvalidoException;
import espm.qsoftaigovernance.governanca.application.ReferenciaConsumoIaInvalidaException;
import espm.qsoftaigovernance.governanca.interfaces.ConsumoIaController;
import espm.qsoftaigovernance.governanca.interfaces.ConsumoIaExceptionHandler;
import espm.qsoftaigovernance.governanca.interfaces.HttpExceptionHandler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ConsumoIaExceptionHandlerTests {

    private static final String PAYLOAD_VALIDO = """
            {"id":"U","ocorridoEm":"2026-09-02T10:15:00","colaboradorId":"E","empresaId":"C",
             "departamentoId":"D","ferramentaId":"T","modeloId":"M","aplicacao":"Teste",
             "quantidadeRequisicoes":1,"tokensEntrada":1,"tokensSaida":1,"status":"success"}
            """;

    @ParameterizedTest
    @MethodSource("falhasInternas")
    void falhaInternaDoConsumoRetorna500SemDetalhes(RuntimeException falha) throws Exception {
        verificarErro(mvc(falha), 500, "ERRO_INTERNO");
    }

    static Stream<Arguments> falhasInternas() {
        return Stream.of(
                Arguments.of(new IllegalArgumentException("SEGREDO_INTERNO")),
                Arguments.of(new HttpMessageNotWritableException("SEGREDO_INTERNO")),
                Arguments.of(new DataIntegrityViolationException("SEGREDO_INTERNO",
                        new SQLException("SEGREDO_INTERNO", "23502"))),
                Arguments.of(new IllegalStateException("SEGREDO_INTERNO"))
        );
    }

    @ParameterizedTest
    @MethodSource("falhasEsperadas")
    void somenteErrosEsperadosRecebemCodigosDeConsumo(RuntimeException falha, int status, String codigo)
            throws Exception {
        verificarErro(mvc(falha), status, codigo);
    }

    static Stream<Arguments> falhasEsperadas() {
        return Stream.of(
                Arguments.of(new ConsumoIaInvalidoException("SEGREDO_INTERNO"), 400, "CONSUMO_INVALIDO"),
                Arguments.of(new ConsumoIaDuplicadoException("SEGREDO_INTERNO"), 409, "CONSUMO_DUPLICADO"),
                Arguments.of(new ReferenciaConsumoIaInvalidaException(new RuntimeException("SEGREDO_INTERNO")),
                        422, "REFERENCIAS_INVALIDAS")
        );
    }

    @Test
    void erroDeOutroControllerNaoRecebeCodigoDeConsumo() throws Exception {
        var resposta = mvc(new IllegalStateException()).perform(get("/outro-modulo"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value("ERRO_INTERNO"))
                .andReturn().getResponse();
        assertThat(resposta.getContentAsString()).doesNotContain("CONSUMO_INVALIDO", "SEGREDO_INTERNO");
    }

    private static MockMvc mvc(RuntimeException falha) {
        var consulta = mock(ConsultarConsumoIaUseCase.class);
        when(consulta.consultarPorId(anyString(), anyString())).thenThrow(falha);
        return MockMvcBuilders.standaloneSetup(new ConsumoIaController(
                        comando -> { throw falha; }, consulta, empresaId -> {
                        }),
                        new OutroController())
                .setControllerAdvice(new ConsumoIaExceptionHandler(), new HttpExceptionHandler())
                .build();
    }

    private static void verificarErro(MockMvc mvc, int esperado, String codigo) throws Exception {
        var resposta = mvc.perform(post("/api/v1/consumos-ia").contentType(MediaType.APPLICATION_JSON)
                        .content(PAYLOAD_VALIDO))
                .andExpect(status().is(esperado))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.codigo").value(codigo))
                .andReturn().getResponse();
        assertThat(resposta.getContentAsString()).doesNotContain("SEGREDO_INTERNO", "java.sql", "23502", "stackTrace");
    }

    @Test
    void consultaInvalidaRetorna400SemExporParametro() throws Exception {
        var resposta = mvc(new ConsultaConsumoIaInvalidaException(new IllegalArgumentException("SEGREDO_INTERNO")))
                .perform(get("/api/v1/consumos-ia/U").param("empresaId", "C"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("CONSULTA_INVALIDA"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andReturn().getResponse();
        assertThat(resposta.getContentAsString()).doesNotContain("SEGREDO_INTERNO");
    }

    @Test
    void erroInesperadoDaConsultaContinua500() throws Exception {
        var resposta = mvc(new IllegalArgumentException("SEGREDO_INTERNO"))
                .perform(get("/api/v1/consumos-ia/U").param("empresaId", "C"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value("ERRO_INTERNO"))
                .andReturn().getResponse();
        assertThat(resposta.getContentAsString()).doesNotContain("SEGREDO_INTERNO");
    }

    @RestController
    @TestComponent
    static class OutroController {
        @GetMapping("/outro-modulo")
        String consultar() { throw new IllegalArgumentException("SEGREDO_INTERNO"); }
    }
}
