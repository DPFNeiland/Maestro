package espm.qsoftaigovernance.organizacao.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DepartamentoSpringDataRepository extends JpaRepository<DepartamentoJpaEntity, String> {

    Optional<DepartamentoJpaEntity> findByIdAndEmpresa_Id(String id, String empresaId);
}
