package espm.qsoftaigovernance.governanca.application;

import java.time.LocalDateTime;
import java.util.Optional;

/** Porta de entrada para leitura dos registros de consumo de tokens e IA. */
public interface ConsultarConsumoIaUseCase {

    Optional<ConsumoIaDetalhe> consultarPorId(String empresaId, String registroId);

    PaginaConsumoIa consultarPorEmpresaEPeriodo(
            String empresaId,
            LocalDateTime inicioInclusivo,
            LocalDateTime fimExclusivo,
            int pagina,
            int tamanho
    );
}
