package espm.qsoftaigovernance.gatewayia.application;

import espm.qsoftaigovernance.gatewayia.domain.RespostaIa;
import espm.qsoftaigovernance.gatewayia.domain.SolicitacaoIa;

/** Ponto de entrada do gateway para geração de uma resposta de IA. */
public interface GerarRespostaIaUseCase {

    RespostaIa gerar(ContextoUsoIa contexto, SolicitacaoIa solicitacao);
}
