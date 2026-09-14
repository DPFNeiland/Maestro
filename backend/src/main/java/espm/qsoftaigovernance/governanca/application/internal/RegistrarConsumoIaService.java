package espm.qsoftaigovernance.governanca.application.internal;

import espm.qsoftaigovernance.governanca.application.ConsumoIaDetalhe;
import espm.qsoftaigovernance.governanca.application.ConsumoIaInvalidoException;
import espm.qsoftaigovernance.governanca.application.RegistrarConsumoIaCommand;
import espm.qsoftaigovernance.governanca.application.RegistrarConsumoIaUseCase;
import espm.qsoftaigovernance.governanca.application.ValidarConsumoIaUseCase;
import espm.qsoftaigovernance.governanca.application.spi.RegistroConsumoIaRepository;
import espm.qsoftaigovernance.governanca.domain.RegistroConsumoIa;
import espm.qsoftaigovernance.governanca.domain.RegistroConsumoIaId;
import espm.qsoftaigovernance.governanca.domain.StatusConsumoIa;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/** Centraliza validação e gravação de um registro de consumo de IA. */
@Service
public class RegistrarConsumoIaService implements RegistrarConsumoIaUseCase, ValidarConsumoIaUseCase {

    private final RegistroConsumoIaRepository repository;

    public RegistrarConsumoIaService(RegistroConsumoIaRepository repository) {
        this.repository = Objects.requireNonNull(repository, "O repositório de consumo de IA é obrigatório");
    }

    @Override
    @Transactional
    public ConsumoIaDetalhe registrar(RegistrarConsumoIaCommand comando) {
        var registro = validarComando(comando);
        return ConsumoIaDetalheMapper.mapear(repository.salvar(registro));
    }

    @Override
    public void validar(RegistrarConsumoIaCommand comando) {
        validarComando(comando);
    }

    private static RegistroConsumoIa validarComando(RegistrarConsumoIaCommand comando) {
        if (comando == null) {
            throw new ConsumoIaInvalidoException("Os dados do consumo de IA são obrigatórios");
        }

        try {
            return new RegistroConsumoIa(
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
        } catch (IllegalArgumentException exception) {
            // Não envolve o repositório: falhas do adaptador não são validações do cliente.
            throw new ConsumoIaInvalidoException(exception);
        }
    }
}
