package espm.qsoftaigovernance.governanca.application;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Porta de entrada para leitura dos registros de consumo de tokens e IA.
 *
 * <p>O {@code empresaId} representa o escopo autorizado da chamada. Adaptadores HTTP
 * devem obtê-lo do contexto autenticado, nunca de um parâmetro livre enviado pelo usuário.</p>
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
}
