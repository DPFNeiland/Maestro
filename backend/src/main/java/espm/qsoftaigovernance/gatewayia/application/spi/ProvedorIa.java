package espm.qsoftaigovernance.gatewayia.application.spi;

import espm.qsoftaigovernance.gatewayia.domain.RespostaIa;
import espm.qsoftaigovernance.gatewayia.domain.SolicitacaoIa;

/** Porta de saída implementada por adapters de provedores de IA. */
public interface ProvedorIa {

    RespostaIa gerar(SolicitacaoIa solicitacao);
}
