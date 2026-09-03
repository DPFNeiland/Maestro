package espm.qsoftaigovernance.governanca.interfaces;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;
import espm.qsoftaigovernance.governanca.application.RegistrarConsumoIaCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Contrato HTTP; limites e regras do consumo continuam no serviço/domínio. */
public record RegistrarConsumoIaRequest(
        @NotBlank String id,
        @NotNull @JsonFormat(pattern = "uuuu-MM-dd'T'HH:mm:ss", lenient = OptBoolean.FALSE)
        LocalDateTime ocorridoEm,
        @NotBlank String colaboradorId,
        @NotBlank String empresaId,
        @NotBlank String departamentoId,
        @NotBlank String ferramentaId,
        @NotBlank String modeloId,
        @NotBlank String aplicacao,
        @NotNull Integer quantidadeRequisicoes,
        @NotNull Long tokensEntrada,
        @NotNull Long tokensSaida,
        BigDecimal latenciaMs,
        @NotBlank String status,
        String projetoId,
        String centroCusto
) {
    RegistrarConsumoIaCommand paraComando() {
        return new RegistrarConsumoIaCommand(
                id, ocorridoEm, colaboradorId, empresaId, departamentoId,
                ferramentaId, modeloId, aplicacao, quantidadeRequisicoes,
                tokensEntrada, tokensSaida, latenciaMs, status, projetoId, centroCusto
        );
    }
}
