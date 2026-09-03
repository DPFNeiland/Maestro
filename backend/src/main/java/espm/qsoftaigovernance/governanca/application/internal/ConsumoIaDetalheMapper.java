package espm.qsoftaigovernance.governanca.application.internal;

import espm.qsoftaigovernance.governanca.application.ConsumoIaDetalhe;
import espm.qsoftaigovernance.governanca.domain.RegistroConsumoIa;

final class ConsumoIaDetalheMapper {

    private ConsumoIaDetalheMapper() {
    }

    static ConsumoIaDetalhe mapear(RegistroConsumoIa registro) {
        return new ConsumoIaDetalhe(
                registro.id().valor(),
                registro.ocorridoEm(),
                registro.colaboradorId(),
                registro.empresaId(),
                registro.departamentoId(),
                registro.ferramentaId(),
                registro.modeloId(),
                registro.aplicacao(),
                registro.quantidadeRequisicoes(),
                registro.tokensEntrada(),
                registro.tokensSaida(),
                registro.latenciaMs(),
                registro.status().codigo(),
                registro.projetoId(),
                registro.centroCusto()
        );
    }
}
