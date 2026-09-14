package espm.qsoftaigovernance.organizacao.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CargoSpringDataRepository extends JpaRepository<CargoJpaEntity, String> {

    Optional<CargoJpaEntity> findByIdAndEmpresa_Id(String id, String empresaId);
}
