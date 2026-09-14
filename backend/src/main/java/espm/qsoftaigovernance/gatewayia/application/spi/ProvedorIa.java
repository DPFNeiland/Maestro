package espm.qsoftaigovernance.gatewayia.application.spi;

import espm.qsoftaigovernance.gatewayia.domain.RespostaIa;
import espm.qsoftaigovernance.gatewayia.domain.SolicitacaoIa;

import java.util.Objects;

/** Porta de saída implementada por adapters de provedores de IA. */
public interface ProvedorIa {

    Identificacao identificar(SolicitacaoIa solicitacao);

    RespostaIa gerar(SolicitacaoIa solicitacao);

    record Identificacao(String provedor, String modelo) {

        public Identificacao {
            Objects.requireNonNull(provedor, "O provedor é obrigatório");
            Objects.requireNonNull(modelo, "O modelo é obrigatório");
            if (provedor.isBlank() || modelo.isBlank()) {
                throw new IllegalArgumentException("Provedor e modelo não podem ser vazios");
            }
        }
    }
}
