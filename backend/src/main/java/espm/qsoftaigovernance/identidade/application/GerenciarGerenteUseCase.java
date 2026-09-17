package espm.qsoftaigovernance.identidade.application;

import espm.qsoftaigovernance.organizacao.application.EstruturaOrganizacionalUseCase.Cargo;
import espm.qsoftaigovernance.organizacao.application.EstruturaOrganizacionalUseCase.Departamento;
import espm.qsoftaigovernance.organizacao.application.EstruturaOrganizacionalUseCase.Empresa;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface GerenciarGerenteUseCase {

    GerenteDetalhe promover(String empresaId, PromoverGerente comando);

    GerenteDetalhe atualizar(String empresaId, String gerenteId, AtualizarGerente comando);

    void despromover(String empresaId, String gerenteId);

    Optional<GerenteDetalhe> consultar(String empresaId, String gerenteId);

    PaginaGerentes listar(String empresaId, String departamentoId, int pagina, int tamanho);

    record PromoverGerente(String funcionarioId, boolean principal) {
    }

    record AtualizarGerente(String departamentoId, boolean principal) {
    }

    record GerenteDetalhe(
            String id,
            String email,
            Empresa empresa,
            Departamento departamento,
            Cargo cargo,
            String senioridade,
            LocalDate dataContratacao,
            String centroCusto,
            boolean ativo,
            boolean principal,
            PapelAcesso perfil
    ) {
    }

    record PaginaGerentes(
            List<GerenteDetalhe> itens,
            int pagina,
            int tamanho,
            long totalElementos,
            int totalPaginas
    ) {
        public PaginaGerentes {
            itens = List.copyOf(itens);
        }
    }
}
