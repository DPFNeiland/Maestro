package espm.qsoftaigovernance.organizacao.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpresaSpringDataRepository extends JpaRepository<EmpresaJpaEntity, String> {
}
