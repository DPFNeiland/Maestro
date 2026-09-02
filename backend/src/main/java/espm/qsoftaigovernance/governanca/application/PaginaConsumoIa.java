package espm.qsoftaigovernance.governanca.application;

import java.util.List;
import java.util.Objects;

/** Página imutável de registros de consumo exposta pelos casos de uso. */
public record PaginaConsumoIa(
        List<ConsumoIaDetalhe> itens,
        int pagina,
        int tamanho,
        long totalElementos,
        int totalPaginas
) {

    public PaginaConsumoIa {
        itens = List.copyOf(Objects.requireNonNull(itens, "Os itens da página são obrigatórios"));
    }
}
