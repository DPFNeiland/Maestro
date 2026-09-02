package espm.qsoftaigovernance.governanca.application.spi;

import espm.qsoftaigovernance.governanca.domain.RegistroConsumoIa;

import java.util.List;
import java.util.Objects;

/** Resultado paginado independente da tecnologia de persistência. */
public record PaginaRegistroConsumoIa(
        List<RegistroConsumoIa> itens,
        int pagina,
        int tamanho,
        long totalElementos,
        int totalPaginas
) {

    public PaginaRegistroConsumoIa {
        itens = List.copyOf(Objects.requireNonNull(itens, "Os itens da página são obrigatórios"));
    }
}
