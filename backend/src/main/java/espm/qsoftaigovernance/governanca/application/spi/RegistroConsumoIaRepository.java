package espm.qsoftaigovernance.governanca.application.spi;

import espm.qsoftaigovernance.governanca.application.ConsumoIaDuplicadoException;
import espm.qsoftaigovernance.governanca.application.ReferenciaConsumoIaInvalidaException;
import espm.qsoftaigovernance.governanca.domain.RegistroConsumoIa;
import espm.qsoftaigovernance.governanca.domain.RegistroConsumoIaId;

import java.time.LocalDateTime;
import java.util.Optional;

/** Porta de persistência dos registros de consumo de IA. */
public interface RegistroConsumoIaRepository {

    RegistroConsumoIa salvar(RegistroConsumoIa registro)
            throws ConsumoIaDuplicadoException, ReferenciaConsumoIaInvalidaException;

    Optional<RegistroConsumoIa> buscarPorIdEEmpresa(
            RegistroConsumoIaId registroId,
            String empresaId
    );

    PaginaRegistroConsumoIa buscarPorEmpresaEPeriodo(
            String empresaId,
            LocalDateTime inicioInclusivo,
            LocalDateTime fimExclusivo,
            int pagina,
            int tamanho
    );

    PaginaRegistroConsumoIa buscarPorFuncionarioEDepartamento(
            String empresaId,
            String departamentoId,
            String funcionarioId,
            LocalDateTime inicioInclusivo,
            LocalDateTime fimExclusivo,
            int pagina,
            int tamanho
    );
}
