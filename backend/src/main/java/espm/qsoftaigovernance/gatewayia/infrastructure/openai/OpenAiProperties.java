package espm.qsoftaigovernance.gatewayia.infrastructure.openai;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;
import java.time.Duration;

/** Configuração externa do primeiro provedor real do gateway. */
@ConfigurationProperties("gateway.ia.openai")
public record OpenAiProperties(
        URI baseUrl,
        String apiKey,
        String modelo,
        Duration timeout,
        int maximoCaracteresEntrada,
        int maximoTokensSaida
) {

    public OpenAiProperties {
        validarBaseUrl(baseUrl);
        apiKey = apiKey == null ? "" : apiKey.strip();
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("O modelo padrão da OpenAI é obrigatório");
        }
        modelo = modelo.strip();
        if (timeout == null || timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException("O timeout da OpenAI deve ser positivo");
        }
        if (maximoCaracteresEntrada <= 0 || maximoTokensSaida <= 0) {
            throw new IllegalArgumentException("Os limites de entrada e saída da OpenAI devem ser positivos");
        }
    }

    URI responsesEndpoint() {
        var base = baseUrl.toString().replaceFirst("/+$", "");
        return URI.create(base + "/responses");
    }

    boolean possuiCredencial() {
        return !apiKey.isBlank();
    }

    @Override
    public String toString() {
        return "OpenAiProperties[baseUrl=" + baseUrl
                + ", apiKey=<redacted>, modelo=" + modelo
                + ", timeout=" + timeout
                + ", maximoCaracteresEntrada=" + maximoCaracteresEntrada
                + ", maximoTokensSaida=" + maximoTokensSaida + "]";
    }

    private static void validarBaseUrl(URI baseUrl) {
        if (baseUrl == null || !baseUrl.isAbsolute() || baseUrl.getHost() == null
                || baseUrl.getRawQuery() != null || baseUrl.getRawFragment() != null
                || baseUrl.getUserInfo() != null) {
            throw new IllegalArgumentException("A URL base da OpenAI é inválida");
        }

        var https = "https".equalsIgnoreCase(baseUrl.getScheme());
        var loopbackHttp = "http".equalsIgnoreCase(baseUrl.getScheme())
                && ("127.0.0.1".equals(baseUrl.getHost()) || "localhost".equalsIgnoreCase(baseUrl.getHost()));
        if (!https && !loopbackHttp) {
            throw new IllegalArgumentException("A URL base da OpenAI deve usar HTTPS");
        }
    }
}
