package espm.qsoftaigovernance.gatewayia.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

interface MetadadoUsoIaSpringDataRepository extends JpaRepository<MetadadoUsoIaJpaEntity, UUID> {
}
