package espm.qsoftaigovernance.governanca.application;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Porta de entrada para leitura dos registros de consumo de tokens e IA. */
public interface ConsultarConsumoIaUseCase {

    Optional<ConsumoIaDetalhe> consultarPorId(String empresaId, String registroId);

    List<ConsumoIaDetalhe> consultarPorEmpresaEPeriodo(
            String empresaId,
            LocalDateTime inicioInclusivo,
            LocalDateTime fimExclusivo
    );
}
