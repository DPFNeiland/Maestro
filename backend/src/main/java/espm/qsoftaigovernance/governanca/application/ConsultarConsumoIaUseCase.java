package espm.qsoftaigovernance.governanca.application;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Porta de entrada para leitura dos registros de consumo de tokens e IA.
 *
 * <p>Em produção, o {@code empresaId} deve ser obtido/validado no contexto autenticado.
 * O adaptador local, restrito a dev/test, aceita esse filtro explicitamente; ele não
 * comprova autorização e não deve ser exposto publicamente antes de JWT/RBAC.</p>
 */
public interface ConsultarConsumoIaUseCase {

    Optional<ConsumoIaDetalhe> consultarPorId(String empresaId, String registroId);

    PaginaConsumoIa consultarPorEmpresaEPeriodo(
            String empresaId,
            LocalDateTime inicioInclusivo,
            LocalDateTime fimExclusivo,
            int pagina,
            int tamanho
    );

    PaginaConsumoIa consultarPorFuncionarioEDepartamento(
            String empresaId,
            String departamentoId,
            String funcionarioId,
            LocalDateTime inicioInclusivo,
            LocalDateTime fimExclusivo,
            int pagina,
            int tamanho
    );
}
