package espm.qsoftaigovernance.governanca.infrastructure.persistence;

import espm.qsoftaigovernance.governanca.application.spi.PaginaRegistroConsumoIa;
import espm.qsoftaigovernance.governanca.application.spi.RegistroConsumoIaRepository;
import espm.qsoftaigovernance.governanca.domain.RegistroConsumoIa;
import espm.qsoftaigovernance.governanca.domain.RegistroConsumoIaId;
import espm.qsoftaigovernance.governanca.domain.StatusConsumoIa;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/** Adaptador JPA para leitura e gravação de registros em {@code ai_usage_logs}. */
@Repository
public class RegistroConsumoIaRepositoryJpa implements RegistroConsumoIaRepository {

    private final RegistroUsoIaSpringDataRepository springDataRepository;
    private final EntityManager entityManager;

    public RegistroConsumoIaRepositoryJpa(
            RegistroUsoIaSpringDataRepository springDataRepository,
            EntityManager entityManager
    ) {
        this.springDataRepository = Objects.requireNonNull(
                springDataRepository,
                "O repositório Spring Data de consumo é obrigatório"
        );
        this.entityManager = Objects.requireNonNull(entityManager, "O EntityManager é obrigatório");
    }

    @Override
    public RegistroConsumoIa salvar(RegistroConsumoIa registro) {
        Objects.requireNonNull(registro, "O registro de consumo é obrigatório");

        var ferramenta = entityManager.getReference(
                FerramentaIaJpaEntity.class,
                registro.ferramentaId()
        );
        var modelo = entityManager.getReference(
                ModeloIaJpaEntity.class,
                registro.modeloId()
        );

        var entidade = new RegistroUsoIaJpaEntity(
                registro.id().valor(),
                registro.ocorridoEm(),
                registro.colaboradorId(),
                registro.empresaId(),
                registro.departamentoId(),
                ferramenta,
                modelo,
                registro.aplicacao(),
                registro.quantidadeRequisicoes(),
                registro.tokensEntrada(),
                registro.tokensSaida(),
                registro.latenciaMs(),
                registro.status().codigo(),
                registro.projetoId(),
                registro.centroCusto()
        );

        entityManager.persist(entidade);
        return registro;
    }

    @Override
    public Optional<RegistroConsumoIa> buscarPorId(RegistroConsumoIaId registroId) {
        Objects.requireNonNull(registroId, "O identificador do consumo é obrigatório");
        return springDataRepository.findById(registroId.valor())
                .map(RegistroConsumoIaRepositoryJpa::mapear);
    }

    @Override
    public Optional<RegistroConsumoIa> buscarPorIdEEmpresa(
            RegistroConsumoIaId registroId,
            String empresaId
    ) {
        Objects.requireNonNull(registroId, "O identificador do consumo é obrigatório");
        Objects.requireNonNull(empresaId, "O identificador da empresa é obrigatório");
        return springDataRepository.findByIdAndEmpresaId(registroId.valor(), empresaId)
                .map(RegistroConsumoIaRepositoryJpa::mapear);
    }

    @Override
    public PaginaRegistroConsumoIa buscarPorEmpresaEPeriodo(
            String empresaId,
            LocalDateTime inicioInclusivo,
            LocalDateTime fimExclusivo,
            int pagina,
            int tamanho
    ) {
        var resultado = springDataRepository.buscarPorEmpresaEPeriodo(
                empresaId,
                inicioInclusivo,
                fimExclusivo,
                PageRequest.of(pagina, tamanho)
        );

        var itens = resultado.getContent().stream()
                .map(RegistroConsumoIaRepositoryJpa::mapear)
                .toList();

        return new PaginaRegistroConsumoIa(
                itens,
                resultado.getNumber(),
                resultado.getSize(),
                resultado.getTotalElements(),
                resultado.getTotalPages()
        );
    }

    private static RegistroConsumoIa mapear(RegistroUsoIaJpaEntity entidade) {
        return new RegistroConsumoIa(
                new RegistroConsumoIaId(entidade.getId()),
                entidade.getOcorridoEm(),
                entidade.getColaboradorId(),
                entidade.getEmpresaId(),
                entidade.getDepartamentoId(),
                entidade.getFerramenta().getId(),
                entidade.getModelo().getId(),
                entidade.getAplicacao(),
                entidade.getQuantidadeRequisicoes(),
                entidade.getTokensEntrada(),
                entidade.getTokensSaida(),
                entidade.getLatenciaMs(),
                StatusConsumoIa.de(entidade.getStatus()),
                entidade.getProjetoId(),
                entidade.getCentroCusto()
        );
    }
}
