package espm.qsoftaigovernance.organizacao.application.spi;

import espm.qsoftaigovernance.organizacao.application.GerenciaOrganizacionalUseCase.Gerente;
import espm.qsoftaigovernance.organizacao.application.GerenciaOrganizacionalUseCase.PaginaColaboradores;
import espm.qsoftaigovernance.organizacao.application.GerenciaOrganizacionalUseCase.PaginaGerentes;
import espm.qsoftaigovernance.organizacao.application.EstruturaOrganizacionalUseCase.Colaborador;

import java.util.Optional;

public interface GerenciaOrganizacionalRepository {

    Gerente promover(String empresaId, String funcionarioId, boolean principal);

    Gerente atualizar(String empresaId, String gerenteId, String departamentoId, boolean principal);

    void despromover(String empresaId, String gerenteId);

    void removerCondicaoPrincipal(String empresaId, String gerenteId);

    Optional<Gerente> consultar(String empresaId, String gerenteId);

    PaginaGerentes listar(String empresaId, String departamentoId, int pagina, int tamanho);

    Optional<Colaborador> consultarFuncionario(String empresaId, String departamentoId, String funcionarioId);

    PaginaColaboradores listarFuncionarios(
            String empresaId, String departamentoId, int pagina, int tamanho
    );
}
