package espm.qsoftaigovernance.organizacao.application;

import espm.qsoftaigovernance.organizacao.application.EstruturaOrganizacionalUseCase.Colaborador;

import java.util.List;
import java.util.Optional;

/** Mantém o vínculo organizacional de gerentes e expõe a equipe estritamente por departamento. */
public interface GerenciaOrganizacionalUseCase {

    Gerente promover(String empresaId, String funcionarioId, boolean principal);

    Gerente atualizar(String empresaId, String gerenteId, String departamentoId, boolean principal);

    void despromover(String empresaId, String gerenteId);

    void removerCondicaoPrincipal(String empresaId, String gerenteId);

    Optional<Gerente> consultar(String empresaId, String gerenteId);

    PaginaGerentes listar(String empresaId, String departamentoId, int pagina, int tamanho);

    Optional<Colaborador> consultarFuncionario(
            String empresaId, String departamentoId, String funcionarioId
    );

    PaginaColaboradores listarFuncionarios(
            String empresaId, String departamentoId, int pagina, int tamanho
    );

    record Gerente(Colaborador funcionario, boolean principal) {
    }

    record PaginaGerentes(
            List<Gerente> itens,
            int pagina,
            int tamanho,
            long totalElementos,
            int totalPaginas
    ) {
        public PaginaGerentes {
            itens = List.copyOf(itens);
        }
    }

    record PaginaColaboradores(
            List<Colaborador> itens,
            int pagina,
            int tamanho,
            long totalElementos,
            int totalPaginas
    ) {
        public PaginaColaboradores {
            itens = List.copyOf(itens);
        }
    }
}
