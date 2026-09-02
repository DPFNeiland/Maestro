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
        validarMetadados(itens.size(), pagina, tamanho, totalElementos, totalPaginas);
    }

    private static void validarMetadados(
            int quantidadeItens,
            int pagina,
            int tamanho,
            long totalElementos,
            int totalPaginas
    ) {
        if (pagina < 0) {
            throw new IllegalArgumentException("O número da página não pode ser negativo");
        }
        if (tamanho < 1) {
            throw new IllegalArgumentException("O tamanho da página deve ser positivo");
        }
        if (quantidadeItens > tamanho) {
            throw new IllegalArgumentException("A página não pode conter mais itens que o tamanho informado");
        }
        if (totalElementos < 0) {
            throw new IllegalArgumentException("O total de elementos não pode ser negativo");
        }

        var totalPaginasEsperado = totalElementos == 0
                ? 0
                : (int) Math.ceil((double) totalElementos / tamanho);
        if (totalPaginas != totalPaginasEsperado) {
            throw new IllegalArgumentException("O total de páginas é incompatível com os demais metadados");
        }
    }
}
