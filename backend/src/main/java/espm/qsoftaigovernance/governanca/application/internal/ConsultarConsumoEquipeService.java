package espm.qsoftaigovernance.governanca.application.internal;

import espm.qsoftaigovernance.governanca.application.ConsultarConsumoEquipeUseCase;
import espm.qsoftaigovernance.governanca.application.ConsultarConsumoIaUseCase;
import espm.qsoftaigovernance.governanca.application.PaginaConsumoIa;
import espm.qsoftaigovernance.identidade.application.EscopoEmpresaUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ConsultarConsumoEquipeService implements ConsultarConsumoEquipeUseCase {

    private final EscopoEmpresaUseCase escopo;
    private final ConsultarConsumoIaUseCase consumos;

    public ConsultarConsumoEquipeService(EscopoEmpresaUseCase escopo, ConsultarConsumoIaUseCase consumos) {
        this.escopo = escopo;
        this.consumos = consumos;
    }

    @Override
    @Transactional(readOnly = true)
    public PaginaConsumoIa consultar(
            String empresaId,
            String departamentoId,
            String funcionarioId,
            LocalDateTime inicioInclusivo,
            LocalDateTime fimExclusivo,
            int pagina,
            int tamanho
    ) {
        escopo.exigirGerenciaSobreFuncionario(empresaId, departamentoId, funcionarioId);
        return consumos.consultarPorFuncionarioEDepartamento(
                empresaId, departamentoId, funcionarioId,
                inicioInclusivo, fimExclusivo, pagina, tamanho
        );
    }
}
