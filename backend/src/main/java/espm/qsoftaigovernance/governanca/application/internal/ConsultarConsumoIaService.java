package espm.qsoftaigovernance.governanca.application.internal;

import espm.qsoftaigovernance.governanca.application.ConsultarConsumoIaUseCase;
import espm.qsoftaigovernance.governanca.application.ConsultaConsumoIaInvalidaException;
import espm.qsoftaigovernance.governanca.application.ConsumoIaDetalhe;
import espm.qsoftaigovernance.governanca.application.PaginaConsumoIa;
import espm.qsoftaigovernance.governanca.application.spi.RegistroConsumoIaRepository;
import espm.qsoftaigovernance.governanca.domain.RegistroConsumoIaId;
import espm.qsoftaigovernance.governanca.domain.TextoConsumoIa;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/** Centraliza as consultas aos registros de consumo de IA. */
@Service
public class ConsultarConsumoIaService implements ConsultarConsumoIaUseCase {

    private static final int TAMANHO_MAXIMO_EMPRESA_ID = 64;
    private static final int TAMANHO_MAXIMO_PAGINA = 100;
    private static final LocalDateTime FIM_MAXIMO_EXCLUSIVO = LocalDateTime.of(10000, 1, 1, 0, 0);

    private final RegistroConsumoIaRepository repository;

    public ConsultarConsumoIaService(RegistroConsumoIaRepository repository) {
        this.repository = Objects.requireNonNull(repository, "O repositório de consumo de IA é obrigatório");
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ConsumoIaDetalhe> consultarPorId(String empresaId, String registroId) {
        final RegistroConsumoIaId identificador;
        final String empresaNormalizada;
        try {
            identificador = new RegistroConsumoIaId(registroId);
            empresaNormalizada = normalizarEmpresaId(empresaId);
        } catch (IllegalArgumentException exception) {
            throw new ConsultaConsumoIaInvalidaException(exception);
        }
        return repository.buscarPorIdEEmpresa(identificador, empresaNormalizada)
                .map(ConsumoIaDetalheMapper::mapear);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginaConsumoIa consultarPorEmpresaEPeriodo(
            String empresaId,
            LocalDateTime inicioInclusivo,
            LocalDateTime fimExclusivo,
            int pagina,
            int tamanho
    ) {
        final String empresaNormalizada;
        try {
            empresaNormalizada = normalizarEmpresaId(empresaId);
            validarPeriodo(inicioInclusivo, fimExclusivo);
            validarPaginacao(pagina, tamanho);
        } catch (IllegalArgumentException exception) {
            // Mantém erros do repositório fora da classificação de entrada inválida.
            throw new ConsultaConsumoIaInvalidaException(exception);
        }

        var resultado = repository.buscarPorEmpresaEPeriodo(
                empresaNormalizada,
                inicioInclusivo,
                fimExclusivo,
                pagina,
                tamanho
        );

        var itens = resultado.itens().stream()
                .map(ConsumoIaDetalheMapper::mapear)
                .toList();

        return new PaginaConsumoIa(
                itens,
                resultado.pagina(),
                resultado.tamanho(),
                resultado.totalElementos(),
                resultado.totalPaginas()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PaginaConsumoIa consultarPorFuncionarioEDepartamento(
            String empresaId,
            String departamentoId,
            String funcionarioId,
            LocalDateTime inicioInclusivo,
            LocalDateTime fimExclusivo,
            int pagina,
            int tamanho
    ) {
        try {
            empresaId = normalizarEmpresaId(empresaId);
            validarIdentificador(departamentoId, "departamento");
            validarIdentificador(funcionarioId, "funcionário");
            validarPeriodo(inicioInclusivo, fimExclusivo);
            validarPaginacao(pagina, tamanho);
        } catch (IllegalArgumentException exception) {
            throw new ConsultaConsumoIaInvalidaException(exception);
        }
        var resultado = repository.buscarPorFuncionarioEDepartamento(
                empresaId, departamentoId, funcionarioId, inicioInclusivo, fimExclusivo, pagina, tamanho
        );
        return new PaginaConsumoIa(
                resultado.itens().stream().map(ConsumoIaDetalheMapper::mapear).toList(),
                resultado.pagina(), resultado.tamanho(), resultado.totalElementos(), resultado.totalPaginas()
        );
    }

    private static String normalizarEmpresaId(String empresaId) {
        if (empresaId == null) {
            throw new IllegalArgumentException("O identificador da empresa é obrigatório");
        }
        TextoConsumoIa.validar(empresaId);
        var normalizado = empresaId.trim();
        if (normalizado.isEmpty()) {
            throw new IllegalArgumentException("O identificador da empresa não pode ser vazio");
        }
        if (normalizado.length() > TAMANHO_MAXIMO_EMPRESA_ID) {
            throw new IllegalArgumentException("O identificador da empresa deve ter no máximo 64 caracteres");
        }
        return normalizado;
    }

    private static void validarIdentificador(String valor, String campo) {
        if (valor == null || valor.isBlank() || valor.length() > TAMANHO_MAXIMO_EMPRESA_ID) {
            throw new IllegalArgumentException("O identificador de " + campo + " é inválido");
        }
        TextoConsumoIa.validar(valor);
    }

    private static void validarPeriodo(LocalDateTime inicioInclusivo, LocalDateTime fimExclusivo) {
        if (inicioInclusivo == null) {
            throw new IllegalArgumentException("O início do período é obrigatório");
        }
        if (fimExclusivo == null) {
            throw new IllegalArgumentException("O fim do período é obrigatório");
        }
        if (inicioInclusivo.getYear() < 1 || inicioInclusivo.getYear() > 9999) {
            throw new IllegalArgumentException("O ano do início deve estar entre 0001 e 9999");
        }
        // O limite exclusivo permite consultar o último segundo aceito na gravação.
        if (fimExclusivo.getYear() < 1 || fimExclusivo.isAfter(FIM_MAXIMO_EXCLUSIVO)) {
            throw new IllegalArgumentException("O fim deve estar entre 0001-01-01T00:00:00 e +10000-01-01T00:00:00");
        }
        if (!inicioInclusivo.isBefore(fimExclusivo)) {
            throw new IllegalArgumentException("O início do período deve ser anterior ao fim");
        }
        if (Duration.between(inicioInclusivo, fimExclusivo).compareTo(Duration.ofDays(31)) > 0) {
            throw new IllegalArgumentException("O período consultado não pode ultrapassar 31 dias");
        }
    }

    private static void validarPaginacao(int pagina, int tamanho) {
        if (pagina < 0) {
            throw new IllegalArgumentException("O número da página não pode ser negativo");
        }
        if (tamanho < 1 || tamanho > TAMANHO_MAXIMO_PAGINA) {
            throw new IllegalArgumentException("O tamanho da página deve estar entre 1 e 100");
        }
        if ((long) pagina * tamanho > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("O deslocamento da página excede o limite suportado");
        }
    }
}
