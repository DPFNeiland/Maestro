package espm.qsoftaigovernance.gatewayia.infrastructure.persistence;

import espm.qsoftaigovernance.gatewayia.application.spi.MetadadoUsoIaRepository;
import espm.qsoftaigovernance.gatewayia.domain.MetadadoUsoIa;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/** Adaptador JPA que persiste exclusivamente o contrato permitido de metadados. */
@Repository
public class MetadadoUsoIaRepositoryJpa implements MetadadoUsoIaRepository {

    private final MetadadoUsoIaSpringDataRepository repository;

    public MetadadoUsoIaRepositoryJpa(MetadadoUsoIaSpringDataRepository repository) {
        this.repository = Objects.requireNonNull(repository, "O repositório de metadados é obrigatório");
    }

    @Override
    @Transactional
    public void salvar(MetadadoUsoIa metadado) {
        Objects.requireNonNull(metadado, "O metadado de uso é obrigatório");
        repository.saveAndFlush(new MetadadoUsoIaJpaEntity(
                metadado.id(), metadado.ocorridoEm(), metadado.tenantId(), metadado.usuarioId(),
                metadado.provedor(), metadado.modelo(), metadado.tokensEntrada(), metadado.tokensSaida(),
                metadado.custoUsd(), metadado.latenciaMs(), metadado.status(), metadado.tipoErro(),
                metadado.codigoErro(), metadado.categoriaRisco(), metadado.requisicaoExternaId()
        ));
    }
}
