package espm.qsoftaigovernance.governanca.domain;

/** Valida o texto original antes de qualquer normalização ou codificação na persistência. */
public final class TextoConsumoIa {

    private TextoConsumoIa() {
    }

    /** Recebe texto não nulo; a obrigatoriedade é validada pelo caso de uso. */
    public static void validar(String valor) {
        for (int indice = 0; indice < valor.length(); indice++) {
            var caractere = valor.charAt(indice);
            if (caractere == 0 || Character.isLowSurrogate(caractere)) {
                throw new IllegalArgumentException("O texto do consumo não pode conter NUL ou Unicode inválido");
            }
            if (Character.isHighSurrogate(caractere)) {
                if (indice + 1 >= valor.length() || !Character.isLowSurrogate(valor.charAt(indice + 1))) {
                    throw new IllegalArgumentException("O texto do consumo não pode conter NUL ou Unicode inválido");
                }
                indice++; // Preserva o par válido, como nos emojis, sem substituir caracteres.
            }
        }
    }
}
