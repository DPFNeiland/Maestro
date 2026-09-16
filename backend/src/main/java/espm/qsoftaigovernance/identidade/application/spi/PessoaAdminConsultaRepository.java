package espm.qsoftaigovernance.identidade.application.spi;

import espm.qsoftaigovernance.identidade.application.ConsultarPessoasAdminUseCase.Catalogos;
import espm.qsoftaigovernance.identidade.application.ConsultarPessoasAdminUseCase.Filtro;
import espm.qsoftaigovernance.identidade.application.ConsultarPessoasAdminUseCase.Pagina;

public interface PessoaAdminConsultaRepository {

    Pagina listar(Filtro filtro);

    Catalogos catalogos();
}

