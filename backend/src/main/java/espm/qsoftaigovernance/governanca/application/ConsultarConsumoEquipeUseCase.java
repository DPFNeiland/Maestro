package espm.qsoftaigovernance.governanca.application;

import java.time.LocalDateTime;

public interface ConsultarConsumoEquipeUseCase {

    PaginaConsumoIa consultar(
            String empresaId,
            String departamentoId,
            String funcionarioId,
            LocalDateTime inicioInclusivo,
            LocalDateTime fimExclusivo,
            int pagina,
            int tamanho
    );
}
