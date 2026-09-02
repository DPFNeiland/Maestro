package espm.qsoftaigovernance.governanca.domain;

import java.util.Arrays;

/** Estados normalizados aceitos para uma requisição de IA. */
public enum StatusConsumoIa {

    SUCESSO("success"),
    ERRO("error"),
    LIMITE_DE_TAXA("rate_limited"),
    TEMPO_ESGOTADO("timeout");

    private final String codigo;

    StatusConsumoIa(String codigo) {
        this.codigo = codigo;
    }

    public String codigo() {
        return codigo;
    }

    public static StatusConsumoIa de(String codigo) {
        if (codigo == null) {
            throw new IllegalArgumentException("O status do consumo de IA é obrigatório");
        }

        TextoConsumoIa.validar(codigo);
        var normalizado = codigo.trim();
        return Arrays.stream(values())
                .filter(status -> status.codigo.equalsIgnoreCase(normalizado))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Status de consumo de IA inválido: " + codigo
                ));
    }
}
