package espm.qsoftaigovernance.gatewayia.application.internal;

import espm.qsoftaigovernance.gatewayia.application.ContextoUsoIa;
import espm.qsoftaigovernance.gatewayia.application.FalhaProvedorIaException;
import espm.qsoftaigovernance.gatewayia.application.GerarRespostaIaUseCase;
import espm.qsoftaigovernance.gatewayia.application.RegistrarBloqueioIaUseCase;
import espm.qsoftaigovernance.gatewayia.application.spi.MetadadoUsoIaRepository;
import espm.qsoftaigovernance.gatewayia.application.spi.ProvedorIa;
import espm.qsoftaigovernance.gatewayia.domain.MetadadoUsoIa;
import espm.qsoftaigovernance.gatewayia.domain.MetadadoUsoIa.Status;
import espm.qsoftaigovernance.gatewayia.domain.RespostaIa;
import espm.qsoftaigovernance.gatewayia.domain.SolicitacaoIa;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.Objects;
import java.util.UUID;

/** Mantém o caso de uso desacoplado do fornecedor selecionado. */
@Service
public class GerarRespostaIaService implements GerarRespostaIaUseCase, RegistrarBloqueioIaUseCase {

    private final ProvedorIa provedor;
    private final MetadadoUsoIaRepository metadados;
    private final Clock clock;

    public GerarRespostaIaService(ProvedorIa provedor, MetadadoUsoIaRepository metadados, Clock clock) {
        this.provedor = Objects.requireNonNull(provedor, "O provedor de IA é obrigatório");
        this.metadados = Objects.requireNonNull(metadados, "O repositório de metadados é obrigatório");
        this.clock = Objects.requireNonNull(clock, "O relógio é obrigatório");
    }

    @Override
    public RespostaIa gerar(ContextoUsoIa contexto, SolicitacaoIa solicitacao) {
        Objects.requireNonNull(contexto, "O contexto de uso é obrigatório");
        Objects.requireNonNull(solicitacao, "A solicitação de IA é obrigatória");
        var identificacao = provedor.identificar(solicitacao);

        try {
            var resposta = provedor.gerar(solicitacao);
            metadados.salvar(new MetadadoUsoIa(
                    UUID.randomUUID(),
                    clock.instant(),
                    contexto.tenantId(),
                    contexto.usuarioId(),
                    resposta.provedor(),
                    resposta.modelo(),
                    resposta.usoTokens() == null ? null : resposta.usoTokens().entrada(),
                    resposta.usoTokens() == null ? null : resposta.usoTokens().saida(),
                    null,
                    BigDecimal.valueOf(resposta.latencia().toMillis()),
                    Status.valueOf(resposta.resultado().name()),
                    null,
                    null,
                    contexto.categoriaRisco(),
                    resposta.requisicaoId()
            ));
            return resposta;
        } catch (FalhaProvedorIaException exception) {
            metadados.salvar(new MetadadoUsoIa(
                    UUID.randomUUID(),
                    clock.instant(),
                    contexto.tenantId(),
                    contexto.usuarioId(),
                    identificacao.provedor(),
                    identificacao.modelo(),
                    null,
                    null,
                    null,
                    null,
                    Status.ERRO,
                    exception.tipo().name(),
                    exception.codigoExterno(),
                    contexto.categoriaRisco(),
                    exception.requisicaoExternaId()
            ));
            throw exception;
        }
    }

    @Override
    public void registrarBloqueio(ContextoUsoIa contexto, String provedor, String modelo) {
        Objects.requireNonNull(contexto, "O contexto de uso é obrigatório");
        metadados.salvar(new MetadadoUsoIa(
                UUID.randomUUID(),
                clock.instant(),
                contexto.tenantId(),
                contexto.usuarioId(),
                provedor,
                modelo,
                null,
                null,
                null,
                null,
                Status.BLOQUEADA,
                null,
                null,
                contexto.categoriaRisco(),
                null
        ));
    }
}
