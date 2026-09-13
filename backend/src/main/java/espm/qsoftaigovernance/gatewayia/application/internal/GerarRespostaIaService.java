package espm.qsoftaigovernance.gatewayia.application.internal;

import espm.qsoftaigovernance.gatewayia.application.GerarRespostaIaUseCase;
import espm.qsoftaigovernance.gatewayia.application.spi.ProvedorIa;
import espm.qsoftaigovernance.gatewayia.domain.RespostaIa;
import espm.qsoftaigovernance.gatewayia.domain.SolicitacaoIa;
import org.springframework.stereotype.Service;

import java.util.Objects;

/** Mantém o caso de uso desacoplado do fornecedor selecionado. */
@Service
public class GerarRespostaIaService implements GerarRespostaIaUseCase {

    private final ProvedorIa provedor;

    public GerarRespostaIaService(ProvedorIa provedor) {
        this.provedor = Objects.requireNonNull(provedor, "O provedor de IA é obrigatório");
    }

    @Override
    public RespostaIa gerar(SolicitacaoIa solicitacao) {
        return provedor.gerar(Objects.requireNonNull(solicitacao, "A solicitação de IA é obrigatória"));
    }
}
