package espm.qsoftaigovernance.governanca;

import espm.qsoftaigovernance.governanca.application.ConsultaConsumoIaInvalidaException;
import espm.qsoftaigovernance.governanca.application.internal.ConsultarConsumoIaService;
import espm.qsoftaigovernance.governanca.application.spi.PaginaRegistroConsumoIa;
import espm.qsoftaigovernance.governanca.application.spi.RegistroConsumoIaRepository;
import espm.qsoftaigovernance.governanca.domain.RegistroConsumoIaId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ConsumoIaConsultaTests {

    private static final LocalDateTime INICIO = LocalDateTime.of(2026, 9, 1, 0, 0);

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "\0C", "C\0", "C\uD800", "C\uDC00",
            "12345678901234567890123456789012345678901234567890123456789012345"})
    void rejeitaEmpresaInvalidaSemConsultarRepositorio(String empresa) {
        var repository = mock(RegistroConsumoIaRepository.class);
        var service = new ConsultarConsumoIaService(repository);
        assertThatThrownBy(() -> service.consultarPorId(empresa, "U"))
                .isInstanceOf(ConsultaConsumoIaInvalidaException.class);
        assertThatThrownBy(() -> service.consultarPorEmpresaEPeriodo(empresa, INICIO, INICIO.plusDays(1), 0, 20))
                .isInstanceOf(ConsultaConsumoIaInvalidaException.class);
        verifyNoInteractions(repository);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "\0U", "U\uD800",
            "12345678901234567890123456789012345678901234567890123456789012345"})
    void rejeitaIdentificadorInvalidoSemConsultarRepositorio(String id) {
        var repository = mock(RegistroConsumoIaRepository.class);
        assertThatThrownBy(() -> new ConsultarConsumoIaService(repository).consultarPorId("C", id))
                .isInstanceOf(ConsultaConsumoIaInvalidaException.class);
        verifyNoInteractions(repository);
    }

    @ParameterizedTest
    @MethodSource("periodosInvalidos")
    void rejeitaPeriodoInvalidoSemConsultarRepositorio(LocalDateTime inicio, LocalDateTime fim) {
        var repository = mock(RegistroConsumoIaRepository.class);
        assertThatThrownBy(() -> new ConsultarConsumoIaService(repository)
                .consultarPorEmpresaEPeriodo("C", inicio, fim, 0, 20))
                .isInstanceOf(ConsultaConsumoIaInvalidaException.class);
        verifyNoInteractions(repository);
    }

    static Stream<Arguments> periodosInvalidos() {
        return Stream.of(Arguments.of(null, INICIO), Arguments.of(INICIO, null),
                Arguments.of(INICIO, INICIO), Arguments.of(INICIO, INICIO.minusSeconds(1)),
                Arguments.of(INICIO, INICIO.plusDays(31).plusNanos(1)),
                Arguments.of(LocalDateTime.MIN, INICIO), Arguments.of(INICIO, LocalDateTime.MAX),
                Arguments.of(INICIO.withYear(0), INICIO.withYear(0).plusDays(1)),
                Arguments.of(LocalDateTime.of(9999, 12, 31, 23, 59, 59),
                        LocalDateTime.of(10000, 1, 1, 0, 0).plusNanos(1)),
                Arguments.of(LocalDateTime.of(10000, 1, 1, 0, 0),
                        LocalDateTime.of(10000, 1, 1, 0, 0).plusSeconds(1)),
                Arguments.of(LocalDateTime.of(9999, 11, 30, 23, 59, 59),
                        LocalDateTime.of(10000, 1, 1, 0, 0)));
    }

    @ParameterizedTest
    @CsvSource({"-1,20", "0,0", "0,101", "2147483647,100"})
    void rejeitaPaginacaoInvalidaSemConsultarRepositorio(int pagina, int tamanho) {
        var repository = mock(RegistroConsumoIaRepository.class);
        assertThatThrownBy(() -> new ConsultarConsumoIaService(repository)
                .consultarPorEmpresaEPeriodo("C", INICIO, INICIO.plusDays(1), pagina, tamanho))
                .isInstanceOf(ConsultaConsumoIaInvalidaException.class);
        verifyNoInteractions(repository);
    }

    @Test
    void aceitaOsLimitesERepassaFiltrosNormalizados() {
        var repository = mock(RegistroConsumoIaRepository.class);
        var fim = INICIO.plusDays(31);
        when(repository.buscarPorEmpresaEPeriodo("C", INICIO, fim, 0, 100))
                .thenReturn(new PaginaRegistroConsumoIa(List.of(), 0, 100, 0, 0));
        when(repository.buscarPorIdEEmpresa(new RegistroConsumoIaId("U"), "C"))
                .thenReturn(Optional.empty());
        var service = new ConsultarConsumoIaService(repository);
        assertThat(service.consultarPorEmpresaEPeriodo(" C ", INICIO, fim, 0, 100).itens()).isEmpty();
        assertThat(service.consultarPorId(" C ", " U ")).isEmpty();
        verify(repository).buscarPorEmpresaEPeriodo("C", INICIO, fim, 0, 100);
        verify(repository).buscarPorIdEEmpresa(new RegistroConsumoIaId("U"), "C");
    }

    @Test
    void aceitaFimExclusivoAposUltimoSegundoPermitidoNaGravacao() {
        var repository = mock(RegistroConsumoIaRepository.class);
        var inicio = LocalDateTime.of(9999, 12, 31, 23, 59, 59);
        var fim = LocalDateTime.of(10000, 1, 1, 0, 0);
        when(repository.buscarPorEmpresaEPeriodo("C", inicio, fim, 0, 20))
                .thenReturn(new PaginaRegistroConsumoIa(List.of(), 0, 20, 0, 0));
        assertThat(new ConsultarConsumoIaService(repository)
                .consultarPorEmpresaEPeriodo("C", inicio, fim, 0, 20).itens()).isEmpty();
        verify(repository).buscarPorEmpresaEPeriodo("C", inicio, fim, 0, 20);
    }

    @Test
    void naoConverteFalhaDoRepositorioEmErroDeEntrada() {
        var repository = mock(RegistroConsumoIaRepository.class);
        var falha = new IllegalArgumentException("Falha interna do adaptador");
        when(repository.buscarPorIdEEmpresa(new RegistroConsumoIaId("U"), "C")).thenThrow(falha);
        when(repository.buscarPorEmpresaEPeriodo("C", INICIO, INICIO.plusDays(1), 0, 20)).thenThrow(falha);
        var service = new ConsultarConsumoIaService(repository);
        assertThatThrownBy(() -> service.consultarPorId("C", "U")).isSameAs(falha);
        assertThatThrownBy(() -> service.consultarPorEmpresaEPeriodo("C", INICIO, INICIO.plusDays(1), 0, 20))
                .isSameAs(falha);
    }
}
