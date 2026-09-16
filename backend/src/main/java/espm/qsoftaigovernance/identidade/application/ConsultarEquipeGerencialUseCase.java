package espm.qsoftaigovernance.identidade.application;

import espm.qsoftaigovernance.organizacao.application.EstruturaOrganizacionalUseCase.Cargo;
import espm.qsoftaigovernance.organizacao.application.EstruturaOrganizacionalUseCase.Departamento;
import espm.qsoftaigovernance.organizacao.application.EstruturaOrganizacionalUseCase.Empresa;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ConsultarEquipeGerencialUseCase {

    PaginaFuncionarios listar(String empresaId, String departamentoId, int pagina, int tamanho);

    Optional<FuncionarioDetalhe> consultar(
            String empresaId, String departamentoId, String funcionarioId
    );

    record FuncionarioDetalhe(
            String id,
            String email,
            Empresa empresa,
            Departamento departamento,
            Cargo cargo,
            String senioridade,
            LocalDate dataContratacao,
            String centroCusto,
            boolean ativo,
            PapelAcesso perfil
    ) {
    }

    record PaginaFuncionarios(
            List<FuncionarioDetalhe> itens,
            int pagina,
            int tamanho,
            long totalElementos,
            int totalPaginas
    ) {
        public PaginaFuncionarios {
            itens = List.copyOf(itens);
        }
    }
}
