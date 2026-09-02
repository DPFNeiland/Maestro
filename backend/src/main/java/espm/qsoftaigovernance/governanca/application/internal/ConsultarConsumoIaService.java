package espm.qsoftaigovernance.governanca.application.internal;

import espm.qsoftaigovernance.governanca.application.ConsultarConsumoIaUseCase;
import espm.qsoftaigovernance.governanca.application.ConsumoIaDetalhe;
import espm.qsoftaigovernance.governanca.application.spi.RegistroConsumoIaRepository;
import espm.qsoftaigovernance.governanca.domain.RegistroConsumoIaId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Centraliza as consultas aos registros de consumo de IA. */
@Service
public class ConsultarConsumoIaService implements ConsultarConsumoIaUseCase {

    private static final int TAMANHO_MAXIMO_EMPRESA_ID = 64;

    private final RegistroConsumoIaRepository repository;

    public ConsultarConsumoIaService(RegistroConsumoIaRepository repository) {
        this.repository = Objects.requireNonNull(repository, "O repositório de consumo de IA é obrigatório");
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ConsumoIaDetalhe> consultarPorId(String empresaId, String registroId) {
        return repository.buscarPorIdEEmpresa(
                        new RegistroConsumoIaId(registroId),
                        normalizarEmpresaId(empresaId)
                )
                .map(ConsumoIaDetalheMapper::mapear);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConsumoIaDetalhe> consultarPorEmpresaEPeriodo(
            String empresaId,
            LocalDateTime inicioInclusivo,
            LocalDateTime fimExclusivo
    ) {
        var empresaNormalizada = normalizarEmpresaId(empresaId);
        validarPeriodo(inicioInclusivo, fimExclusivo);

        return repository.buscarPorEmpresaEPeriodo(
                        empresaNormalizada,
                        inicioInclusivo,
                        fimExclusivo
                ).stream()
                .map(ConsumoIaDetalheMapper::mapear)
                .toList();
    }

    private static String normalizarEmpresaId(String empresaId) {
        if (empresaId == null) {
            throw new IllegalArgumentException("O identificador da empresa é obrigatório");
        }
        var normalizado = empresaId.trim();
        if (normalizado.isEmpty()) {
            throw new IllegalArgumentException("O identificador da empresa não pode ser vazio");
        }
        if (normalizado.length() > TAMANHO_MAXIMO_EMPRESA_ID) {
            throw new IllegalArgumentException("O identificador da empresa deve ter no máximo 64 caracteres");
        }
        return normalizado;
    }

    private static void validarPeriodo(LocalDateTime inicioInclusivo, LocalDateTime fimExclusivo) {
        if (inicioInclusivo == null) {
            throw new IllegalArgumentException("O início do período é obrigatório");
        }
        if (fimExclusivo == null) {
            throw new IllegalArgumentException("O fim do período é obrigatório");
        }
        if (!inicioInclusivo.isBefore(fimExclusivo)) {
            throw new IllegalArgumentException("O início do período deve ser anterior ao fim");
        }
    }
}
