package espm.qsoftaigovernance.governanca.application.internal;

import espm.qsoftaigovernance.governanca.application.ConsumoIaDetalhe;
import espm.qsoftaigovernance.governanca.application.RegistrarConsumoIaCommand;
import espm.qsoftaigovernance.governanca.application.RegistrarConsumoIaUseCase;
import espm.qsoftaigovernance.governanca.application.spi.RegistroConsumoIaRepository;
import espm.qsoftaigovernance.governanca.domain.RegistroConsumoIa;
import espm.qsoftaigovernance.governanca.domain.RegistroConsumoIaId;
import espm.qsoftaigovernance.governanca.domain.StatusConsumoIa;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/** Centraliza validação e gravação de um registro de consumo de IA. */
@Service
public class RegistrarConsumoIaService implements RegistrarConsumoIaUseCase {

    private final RegistroConsumoIaRepository repository;

    public RegistrarConsumoIaService(RegistroConsumoIaRepository repository) {
        this.repository = Objects.requireNonNull(repository, "O repositório de consumo de IA é obrigatório");
    }

    @Override
    @Transactional
    public ConsumoIaDetalhe registrar(RegistrarConsumoIaCommand comando) {
        if (comando == null) {
            throw new IllegalArgumentException("Os dados do consumo de IA são obrigatórios");
        }

        var registro = new RegistroConsumoIa(
                new RegistroConsumoIaId(comando.id()),
                comando.ocorridoEm(),
                comando.colaboradorId(),
                comando.empresaId(),
                comando.departamentoId(),
                comando.ferramentaId(),
                comando.modeloId(),
                comando.aplicacao(),
                comando.quantidadeRequisicoes(),
                comando.tokensEntrada(),
                comando.tokensSaida(),
                comando.latenciaMs(),
                StatusConsumoIa.de(comando.status()),
                comando.projetoId(),
                comando.centroCusto()
        );

        if (repository.buscarPorId(registro.id()).isPresent()) {
            throw new IllegalStateException(
                    "Já existe um consumo de IA com o identificador " + registro.id().valor()
            );
        }

        return ConsumoIaDetalheMapper.mapear(repository.salvar(registro));
    }
}
