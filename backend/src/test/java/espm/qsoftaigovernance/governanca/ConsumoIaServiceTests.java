package espm.qsoftaigovernance.governanca;

import espm.qsoftaigovernance.governanca.application.RegistrarConsumoIaCommand;
import espm.qsoftaigovernance.governanca.application.internal.ConsultarConsumoIaService;
import espm.qsoftaigovernance.governanca.application.internal.RegistrarConsumoIaService;
import espm.qsoftaigovernance.governanca.application.spi.RegistroConsumoIaRepository;
import espm.qsoftaigovernance.governanca.domain.RegistroConsumoIa;
import espm.qsoftaigovernance.governanca.domain.RegistroConsumoIaId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

class ConsumoIaServiceTests {

    private static final LocalDateTime INSTANTE_BASE = LocalDateTime.of(2026, 4, 8, 11, 9, 7);

    @Test
    void registraConsumoValidadoAtravesDaPortaDePersistencia() {
        var repository = new RegistroConsumoIaRepositoryEmMemoria();
        var service = new RegistrarConsumoIaService(repository);

        var resultado = service.registrar(comando(" USAGE-1 ", " EMPRESA-1 ", INSTANTE_BASE));

        assertThat(resultado.id()).isEqualTo("USAGE-1");
        assertThat(resultado.empresaId()).isEqualTo("EMPRESA-1");
        assertThat(resultado.aplicacao()).isEqualTo("Extensão VSCode");
        assertThat(resultado.projetoId()).isNull();
        assertThat(repository.buscarPorId(new RegistroConsumoIaId("USAGE-1"))).isPresent();
    }

    @Test
    void rejeitaComandoNuloOuIdentificadorDuplicado() {
        var repository = new RegistroConsumoIaRepositoryEmMemoria();
        var service = new RegistrarConsumoIaService(repository);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> service.registrar(null))
                .withMessage("Os dados do consumo de IA são obrigatórios");

        service.registrar(comando("USAGE-1", "EMPRESA-1", INSTANTE_BASE));

        assertThatIllegalStateException()
                .isThrownBy(() -> service.registrar(comando("USAGE-1", "EMPRESA-1", INSTANTE_BASE)))
                .withMessage("Já existe um consumo de IA com o identificador USAGE-1");
    }

    @Test
    void rejeitaQuantidadesOuLatenciaNegativas() {
        var repository = new RegistroConsumoIaRepositoryEmMemoria();
        var service = new RegistrarConsumoIaService(repository);
        var base = comando("USAGE-1", "EMPRESA-1", INSTANTE_BASE);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> service.registrar(copiarComMetricas(base, -1, 10L, 20L, BigDecimal.TEN)))
                .withMessage("A quantidade de requisições não pode ser negativa");

        assertThatIllegalArgumentException()
                .isThrownBy(() -> service.registrar(copiarComMetricas(base, 1, -1L, 20L, BigDecimal.TEN)))
                .withMessage("A quantidade de tokens de entrada não pode ser negativa");

        assertThatIllegalArgumentException()
                .isThrownBy(() -> service.registrar(copiarComMetricas(base, 1, 10L, 20L, BigDecimal.valueOf(-1))))
                .withMessage("A latência não pode ser negativa");
    }

    @Test
    void consultaRegistroPorIdentificador() {
        var repository = new RegistroConsumoIaRepositoryEmMemoria();
        var gravacao = new RegistrarConsumoIaService(repository);
        var consulta = new ConsultarConsumoIaService(repository);
        gravacao.registrar(comando("USAGE-1", "EMPRESA-1", INSTANTE_BASE));

        var encontrado = consulta.consultarPorId("EMPRESA-1", "USAGE-1");

        assertThat(encontrado).isPresent();
        assertThat(encontrado.orElseThrow().tokensEntrada()).isEqualTo(1_526);
        assertThat(consulta.consultarPorId("EMPRESA-1", "INEXISTENTE")).isEmpty();
        assertThat(consulta.consultarPorId("OUTRA-EMPRESA", "USAGE-1")).isEmpty();
    }

    @Test
    void consultaEmpresaEmPeriodoComFimExclusivoEOrdenacaoDeterministica() {
        var repository = new RegistroConsumoIaRepositoryEmMemoria();
        var gravacao = new RegistrarConsumoIaService(repository);
        var consulta = new ConsultarConsumoIaService(repository);

        gravacao.registrar(comando("USAGE-2", "EMPRESA-1", INSTANTE_BASE.plusDays(2)));
        gravacao.registrar(comando("USAGE-1", "EMPRESA-1", INSTANTE_BASE));
        gravacao.registrar(comando("USAGE-3", "EMPRESA-1", INSTANTE_BASE.plusMonths(1)));
        gravacao.registrar(comando("USAGE-4", "EMPRESA-2", INSTANTE_BASE.plusDays(1)));

        var resultado = consulta.consultarPorEmpresaEPeriodo(
                " EMPRESA-1 ",
                INSTANTE_BASE,
                INSTANTE_BASE.plusMonths(1)
        );

        assertThat(resultado).extracting("id").containsExactly("USAGE-1", "USAGE-2");
    }

    @Test
    void rejeitaEmpresaOuPeriodoInvalidoNaConsulta() {
        var consulta = new ConsultarConsumoIaService(new RegistroConsumoIaRepositoryEmMemoria());

        assertThatIllegalArgumentException()
                .isThrownBy(() -> consulta.consultarPorEmpresaEPeriodo(" ", INSTANTE_BASE, INSTANTE_BASE.plusDays(1)))
                .withMessage("O identificador da empresa não pode ser vazio");

        assertThatIllegalArgumentException()
                .isThrownBy(() -> consulta.consultarPorEmpresaEPeriodo("EMPRESA-1", INSTANTE_BASE, INSTANTE_BASE))
                .withMessage("O início do período deve ser anterior ao fim");
    }

    private static RegistrarConsumoIaCommand comando(
            String id,
            String empresaId,
            LocalDateTime ocorridoEm
    ) {
        return new RegistrarConsumoIaCommand(
                id,
                ocorridoEm,
                " COLABORADOR-1 ",
                empresaId,
                " DEPARTAMENTO-1 ",
                " FERRAMENTA-1 ",
                " MODELO-1 ",
                " Extensão VSCode ",
                18,
                1_526L,
                3_433L,
                BigDecimal.valueOf(261),
                " success ",
                " ",
                " CC-01 "
        );
    }

    private static RegistrarConsumoIaCommand copiarComMetricas(
            RegistrarConsumoIaCommand base,
            Integer quantidadeRequisicoes,
            Long tokensEntrada,
            Long tokensSaida,
            BigDecimal latenciaMs
    ) {
        return new RegistrarConsumoIaCommand(
                base.id(),
                base.ocorridoEm(),
                base.colaboradorId(),
                base.empresaId(),
                base.departamentoId(),
                base.ferramentaId(),
                base.modeloId(),
                base.aplicacao(),
                quantidadeRequisicoes,
                tokensEntrada,
                tokensSaida,
                latenciaMs,
                base.status(),
                base.projetoId(),
                base.centroCusto()
        );
    }

    private static final class RegistroConsumoIaRepositoryEmMemoria
            implements RegistroConsumoIaRepository {

        private final Map<RegistroConsumoIaId, RegistroConsumoIa> registros = new LinkedHashMap<>();

        @Override
        public RegistroConsumoIa salvar(RegistroConsumoIa registro) {
            registros.put(registro.id(), registro);
            return registro;
        }

        @Override
        public Optional<RegistroConsumoIa> buscarPorId(RegistroConsumoIaId registroId) {
            return Optional.ofNullable(registros.get(registroId));
        }

        @Override
        public Optional<RegistroConsumoIa> buscarPorIdEEmpresa(
                RegistroConsumoIaId registroId,
                String empresaId
        ) {
            return buscarPorId(registroId)
                    .filter(registro -> registro.empresaId().equals(empresaId));
        }

        @Override
        public List<RegistroConsumoIa> buscarPorEmpresaEPeriodo(
                String empresaId,
                LocalDateTime inicioInclusivo,
                LocalDateTime fimExclusivo
        ) {
            return registros.values().stream()
                    .filter(registro -> registro.empresaId().equals(empresaId))
                    .filter(registro -> !registro.ocorridoEm().isBefore(inicioInclusivo))
                    .filter(registro -> registro.ocorridoEm().isBefore(fimExclusivo))
                    .sorted(Comparator.comparing(RegistroConsumoIa::ocorridoEm)
                            .thenComparing(registro -> registro.id().valor()))
                    .toList();
        }
    }
}
