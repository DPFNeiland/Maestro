package espm.qsoftaigovernance.governanca;

import espm.qsoftaigovernance.governanca.application.ConsumoIaInvalidoException;
import espm.qsoftaigovernance.governanca.application.RegistrarConsumoIaCommand;
import espm.qsoftaigovernance.governanca.application.internal.RegistrarConsumoIaService;
import espm.qsoftaigovernance.governanca.application.spi.RegistroConsumoIaRepository;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ConsumoIaEntradaTests {

    @ParameterizedTest
    @ValueSource(strings = {"id", "colaboradorId", "empresaId", "departamentoId", "ferramentaId",
            "modeloId", "aplicacao", "status", "projetoId", "centroCusto"})
    void rejeitaTextoInvalidoEmTodosOsCamposAntesDePersistir(String campo) {
        var repository = mock(RegistroConsumoIaRepository.class);
        var service = new RegistrarConsumoIaService(repository);
        // NUL inclusive nas bordas: trim não deve removê-lo e aceitar o conteúdo.
        for (var valor : List.of("\0success", "success\0", "suc\0cess", "\0",
                "VS\uD800Code", "VS\uDC00Code", "Code\uD800", "\uD800\uD800", "\uDC00\uD800")) {
            assertThatThrownBy(() -> service.registrar(comando(campo, valor, LocalDateTime.of(2026, 9, 2, 10, 0))))
                    .isInstanceOf(ConsumoIaInvalidoException.class);
        }
        verifyNoInteractions(repository);
    }

    @ParameterizedTest
    @ValueSource(strings = {"-9999-01-01T10:15:00", "+999999999-01-01T10:15:00",
            "0000-12-31T23:59:59", "+10000-01-01T00:00:00"})
    void rejeitaDataForaDoContratoAntesDePersistir(String data) {
        var repository = mock(RegistroConsumoIaRepository.class);
        var service = new RegistrarConsumoIaService(repository);
        assertThatThrownBy(() -> service.registrar(comando("", "", LocalDateTime.parse(data))))
                .isInstanceOf(ConsumoIaInvalidoException.class)
                .hasMessage("O ano do consumo deve estar entre 0001 e 9999");
        verifyNoInteractions(repository);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0001-01-01T00:00:00", "9999-12-31T23:59:59", "2030-01-01T12:00:00"})
    void preservaDatasValidasIncluindoLimitesEFuturo(String data) {
        var service = new RegistrarConsumoIaService(repositoryQuePreservaRegistro());
        var resultado = service.registrar(comando("", "", LocalDateTime.parse(data)));
        assertThat(resultado.ocorridoEm()).isEqualTo(LocalDateTime.parse(data));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Extensão ação", "VSCode \uD83D\uDE80", "ação e\u0301 \uD83D\uDC69\u200D\uD83D\uDCBB"})
    void preservaUnicodeValidoSemSubstituirCaracteres(String texto) {
        var service = new RegistrarConsumoIaService(repositoryQuePreservaRegistro());
        var resultado = service.registrar(comando("aplicacao", texto, LocalDateTime.of(2026, 9, 2, 10, 0)));
        assertThat(resultado.aplicacao()).isEqualTo(texto);
    }

    private static RegistroConsumoIaRepository repositoryQuePreservaRegistro() {
        var repository = mock(RegistroConsumoIaRepository.class);
        when(repository.salvar(any())).thenAnswer(invocacao -> invocacao.getArgument(0));
        return repository;
    }

    private static RegistrarConsumoIaCommand comando(String campo, String valor, LocalDateTime data) {
        return new RegistrarConsumoIaCommand(
                campo.equals("id") ? valor : "U", data,
                campo.equals("colaboradorId") ? valor : "E",
                campo.equals("empresaId") ? valor : "C",
                campo.equals("departamentoId") ? valor : "D",
                campo.equals("ferramentaId") ? valor : "T",
                campo.equals("modeloId") ? valor : "M",
                campo.equals("aplicacao") ? valor : "Teste",
                1, 1L, 1L, null,
                campo.equals("status") ? valor : "success",
                campo.equals("projetoId") ? valor : null,
                campo.equals("centroCusto") ? valor : null
        );
    }
}
