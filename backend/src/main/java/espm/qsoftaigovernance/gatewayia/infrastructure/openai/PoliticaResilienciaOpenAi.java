package espm.qsoftaigovernance.gatewayia.infrastructure.openai;

import espm.qsoftaigovernance.gatewayia.application.FalhaProvedorIaException;
import espm.qsoftaigovernance.gatewayia.application.FalhaProvedorIaException.Tipo;

import java.time.Duration;
import java.util.Objects;
import java.util.function.Supplier;

/** Retry com backoff exponencial e circuit breaker do adapter da OpenAI. */
final class PoliticaResilienciaOpenAi {

    private final OpenAiProperties properties;
    private final CircuitBreaker circuitBreaker;

    PoliticaResilienciaOpenAi(OpenAiProperties properties) {
        this.properties = Objects.requireNonNull(properties, "As configurações da OpenAI são obrigatórias");
        this.circuitBreaker = new CircuitBreaker(
                properties.limiarFalhasCircuito(),
                properties.duracaoCircuitoAberto()
        );
    }

    <T> T executar(Supplier<T> operacao) {
        Objects.requireNonNull(operacao, "A operação do provedor é obrigatória");

        for (var tentativa = 1; tentativa <= properties.maximoTentativas(); tentativa++) {
            var permissao = circuitBreaker.autorizar();
            try {
                var resultado = operacao.get();
                circuitBreaker.registrarSucesso(permissao);
                return resultado;
            } catch (FalhaProvedorIaException exception) {
                if (!elegivelParaRetry(exception)) {
                    circuitBreaker.registrarRespostaNaoElegivel(permissao);
                    throw exception;
                }

                circuitBreaker.registrarFalha(permissao);
                if (tentativa == properties.maximoTentativas() || circuitBreaker.estaBloqueando()) {
                    throw exception;
                }
                aguardarBackoff(tentativa);
            } catch (RuntimeException exception) {
                circuitBreaker.registrarRespostaNaoElegivel(permissao);
                throw new FalhaProvedorIaException(Tipo.INDISPONIVEL, false, null, exception);
            }
        }

        throw new IllegalStateException("A política de resiliência terminou sem resultado");
    }

    private static boolean elegivelParaRetry(FalhaProvedorIaException exception) {
        if (!exception.temporaria()) {
            return false;
        }
        return switch (exception.tipo()) {
            case LIMITE, INDISPONIVEL, TEMPO_ESGOTADO -> true;
            default -> false;
        };
    }

    private void aguardarBackoff(int tentativaExecutada) {
        var multiplicador = 1L << Math.min(tentativaExecutada - 1, 30);
        var espera = properties.backoffInicial().multipliedBy(multiplicador);
        try {
            Thread.sleep(espera);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new FalhaProvedorIaException(Tipo.PROCESSAMENTO_CANCELADO, false, null, exception);
        }
    }

    private static final class CircuitBreaker {

        private final int limiarFalhas;
        private final long duracaoAbertoNanos;
        private Estado estado = Estado.FECHADO;
        private int falhasConsecutivas;
        private long abertoAteNanos;
        private long geracao;

        private CircuitBreaker(int limiarFalhas, Duration duracaoAberto) {
            this.limiarFalhas = limiarFalhas;
            this.duracaoAbertoNanos = duracaoAberto.toNanos();
        }

        synchronized Permissao autorizar() {
            if (estado == Estado.ABERTO) {
                if (System.nanoTime() - abertoAteNanos < 0) {
                    throw circuitoAberto();
                }
                estado = Estado.SEMIABERTO;
                return new Permissao(geracao, true);
            }
            if (estado == Estado.SEMIABERTO) {
                throw circuitoAberto();
            }
            return new Permissao(geracao, false);
        }

        synchronized void registrarSucesso(Permissao permissao) {
            if (permissao.geracao() != geracao) {
                return;
            }
            if (permissao.recuperacao() && estado == Estado.SEMIABERTO || estado == Estado.FECHADO) {
                fechar();
            }
        }

        synchronized void registrarRespostaNaoElegivel(Permissao permissao) {
            registrarSucesso(permissao);
        }

        synchronized void registrarFalha(Permissao permissao) {
            if (permissao.geracao() != geracao) {
                return;
            }
            if (permissao.recuperacao() && estado == Estado.SEMIABERTO) {
                abrir();
                return;
            }
            if (estado == Estado.FECHADO && ++falhasConsecutivas >= limiarFalhas) {
                abrir();
            }
        }

        synchronized boolean estaBloqueando() {
            return estado != Estado.FECHADO;
        }

        private void abrir() {
            estado = Estado.ABERTO;
            falhasConsecutivas = 0;
            geracao++;
            var agora = System.nanoTime();
            abertoAteNanos = Long.MAX_VALUE - agora < duracaoAbertoNanos
                    ? Long.MAX_VALUE
                    : agora + duracaoAbertoNanos;
        }

        private void fechar() {
            estado = Estado.FECHADO;
            falhasConsecutivas = 0;
        }

        private static FalhaProvedorIaException circuitoAberto() {
            return new FalhaProvedorIaException(Tipo.CIRCUITO_ABERTO, true, null);
        }

        private enum Estado {
            FECHADO,
            ABERTO,
            SEMIABERTO
        }

        private record Permissao(long geracao, boolean recuperacao) {
        }
    }
}
