package espm.qsoftaigovernance.gatewayia.infrastructure.openai;

import espm.qsoftaigovernance.gatewayia.application.FalhaProvedorIaException;
import espm.qsoftaigovernance.gatewayia.application.FalhaProvedorIaException.Tipo;
import espm.qsoftaigovernance.gatewayia.application.spi.ProvedorIa;
import espm.qsoftaigovernance.gatewayia.domain.RespostaIa;
import espm.qsoftaigovernance.gatewayia.domain.RespostaIa.UsoTokens;
import espm.qsoftaigovernance.gatewayia.domain.SolicitacaoIa;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;

/** Adapter da Responses API. Nenhum tipo do fornecedor ultrapassa esta classe. */
@Component
public class OpenAiResponsesAdapter implements ProvedorIa {

    private static final String PROVEDOR = "openai";

    private final OpenAiProperties properties;
    private final JsonMapper jsonMapper;
    private final HttpClient httpClient;

    @Autowired
    public OpenAiResponsesAdapter(OpenAiProperties properties) {
        this(properties, JsonMapper.builder().build(), HttpClient.newBuilder()
                .connectTimeout(properties.timeout())
                .build());
    }

    OpenAiResponsesAdapter(OpenAiProperties properties, JsonMapper jsonMapper, HttpClient httpClient) {
        this.properties = Objects.requireNonNull(properties, "As configurações da OpenAI são obrigatórias");
        this.jsonMapper = Objects.requireNonNull(jsonMapper, "O conversor JSON é obrigatório");
        this.httpClient = Objects.requireNonNull(httpClient, "O cliente HTTP é obrigatório");
    }

    @Override
    public RespostaIa gerar(SolicitacaoIa solicitacao) {
        Objects.requireNonNull(solicitacao, "A solicitação de IA é obrigatória");
        if (!properties.possuiCredencial()) {
            throw new FalhaProvedorIaException(Tipo.CONFIGURACAO, false, null);
        }

        var inicio = System.nanoTime();
        try {
            var resposta = httpClient.send(criarRequisicao(solicitacao),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            var latencia = Duration.ofNanos(System.nanoTime() - inicio);

            if (resposta.statusCode() < 200 || resposta.statusCode() >= 300) {
                throw mapearErroHttp(resposta.statusCode(), resposta.body());
            }
            return mapearResposta(resposta.body(), latencia);
        } catch (HttpTimeoutException exception) {
            throw new FalhaProvedorIaException(Tipo.TEMPO_ESGOTADO, true, null, exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new FalhaProvedorIaException(Tipo.INDISPONIVEL, true, null, exception);
        } catch (IOException exception) {
            throw new FalhaProvedorIaException(Tipo.INDISPONIVEL, true, null, exception);
        }
    }

    private HttpRequest criarRequisicao(SolicitacaoIa solicitacao) {
        try {
            var corpo = jsonMapper.createObjectNode();
            corpo.put("model", solicitacao.modelo() == null ? properties.modelo() : solicitacao.modelo());
            corpo.put("input", solicitacao.entrada());
            corpo.put("max_output_tokens", solicitacao.maximoTokensSaida());
            corpo.put("store", false);

            return HttpRequest.newBuilder(properties.responsesEndpoint())
                    .timeout(properties.timeout())
                    .header("Authorization", "Bearer " + properties.apiKey())
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonMapper.writeValueAsString(corpo), StandardCharsets.UTF_8))
                    .build();
        } catch (JacksonException exception) {
            throw new FalhaProvedorIaException(Tipo.RESPOSTA_INVALIDA, false, null, exception);
        }
    }

    private RespostaIa mapearResposta(String corpo, Duration latencia) {
        try {
            var raiz = jsonMapper.readTree(corpo);
            if (!"completed".equals(raiz.path("status").asString())) {
                throw new FalhaProvedorIaException(Tipo.RESPOSTA_INVALIDA, false, null);
            }

            var texto = extrairTexto(raiz);
            var uso = raiz.path("usage");
            var tokensEntrada = uso.path("input_tokens").asLong(-1);
            var tokensSaida = uso.path("output_tokens").asLong(-1);
            var tokensTotal = uso.path("total_tokens").asLong(-1);
            if (texto == null || tokensEntrada < 0 || tokensSaida < 0 || tokensTotal < 0) {
                throw new FalhaProvedorIaException(Tipo.RESPOSTA_INVALIDA, false, null);
            }

            return new RespostaIa(
                    PROVEDOR,
                    textoObrigatorio(raiz, "id"),
                    textoObrigatorio(raiz, "model"),
                    texto,
                    new UsoTokens(tokensEntrada, tokensSaida, tokensTotal),
                    latencia
            );
        } catch (FalhaProvedorIaException exception) {
            throw exception;
        } catch (JacksonException | IllegalArgumentException exception) {
            throw new FalhaProvedorIaException(Tipo.RESPOSTA_INVALIDA, false, null, exception);
        }
    }

    private static String extrairTexto(JsonNode raiz) {
        var texto = new StringBuilder();
        for (var item : raiz.path("output")) {
            if (!"message".equals(item.path("type").asString())) {
                continue;
            }
            for (var conteudo : item.path("content")) {
                if ("output_text".equals(conteudo.path("type").asString()) && conteudo.path("text").isString()) {
                    if (!texto.isEmpty()) {
                        texto.append('\n');
                    }
                    texto.append(conteudo.path("text").asString());
                }
            }
        }
        return texto.isEmpty() ? null : texto.toString();
    }

    private static String textoObrigatorio(JsonNode raiz, String campo) {
        var valor = raiz.path(campo);
        if (!valor.isString() || valor.asString().isBlank()) {
            throw new FalhaProvedorIaException(Tipo.RESPOSTA_INVALIDA, false, null);
        }
        return valor.asString();
    }

    private FalhaProvedorIaException mapearErroHttp(int status, String corpo) {
        var codigo = extrairCodigoSeguro(corpo);
        if (status == 401 || status == 403) {
            return new FalhaProvedorIaException(Tipo.AUTENTICACAO, false, codigo);
        }
        if (status == 408) {
            return new FalhaProvedorIaException(Tipo.TEMPO_ESGOTADO, true, codigo);
        }
        if (status == 429) {
            return new FalhaProvedorIaException(Tipo.LIMITE, true, codigo);
        }
        if (status == 400 || status == 404 || status == 409 || status == 422) {
            return new FalhaProvedorIaException(Tipo.REQUISICAO_INVALIDA, false, codigo);
        }
        return new FalhaProvedorIaException(Tipo.INDISPONIVEL, status >= 500, codigo);
    }

    private String extrairCodigoSeguro(String corpo) {
        try {
            var codigo = jsonMapper.readTree(corpo).path("error").path("code");
            if (codigo.isString() && codigo.asString().matches("[A-Za-z0-9._-]{1,100}")) {
                return codigo.asString();
            }
        } catch (JacksonException ignored) {
            // O corpo externo não é propagado quando não segue o contrato esperado.
        }
        return null;
    }
}
