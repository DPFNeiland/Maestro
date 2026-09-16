package espm.qsoftaigovernance.organizacao.application.spi;

import espm.qsoftaigovernance.organizacao.application.AdministrarDepartamentosUseCase.Catalogos;
import espm.qsoftaigovernance.organizacao.application.AdministrarDepartamentosUseCase.DepartamentoResumo;
import espm.qsoftaigovernance.organizacao.application.AdministrarDepartamentosUseCase.Detalhe;
import espm.qsoftaigovernance.organizacao.application.AdministrarDepartamentosUseCase.Filtro;
import espm.qsoftaigovernance.organizacao.application.AdministrarDepartamentosUseCase.Pagina;

public interface DepartamentoAdminRepository {

    Pagina listar(Filtro filtro);

    Catalogos catalogos();

    DepartamentoResumo criar(String id, String empresaId, String nome, String gerenteId, boolean ativo);

    DepartamentoResumo atualizar(String empresaId, String id, String nome, String gerenteId, boolean ativo);

    void alterarStatus(String empresaId, String id, boolean ativo);

    Detalhe consultar(String empresaId, String id);

    boolean empresaExiste(String empresaId);

    boolean gerenteElegivel(String empresaId, String departamentoId, String gerenteId);
}
