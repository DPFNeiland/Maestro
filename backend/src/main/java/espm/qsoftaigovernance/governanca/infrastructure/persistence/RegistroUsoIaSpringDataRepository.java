package espm.qsoftaigovernance.governanca.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Acesso Spring Data restrito ao adaptador de persistência do módulo. */
public interface RegistroUsoIaSpringDataRepository
        extends JpaRepository<RegistroUsoIaJpaEntity, String> {

    Optional<RegistroUsoIaJpaEntity> findByIdAndEmpresaId(String id, String empresaId);

    @Query("""
            SELECT registro
            FROM RegistroUsoIaJpaEntity registro
            WHERE registro.empresaId = :empresaId
              AND registro.ocorridoEm >= :inicioInclusivo
              AND registro.ocorridoEm < :fimExclusivo
            ORDER BY registro.ocorridoEm, registro.id
            """)
    List<RegistroUsoIaJpaEntity> buscarPorEmpresaEPeriodo(
            @Param("empresaId") String empresaId,
            @Param("inicioInclusivo") LocalDateTime inicioInclusivo,
            @Param("fimExclusivo") LocalDateTime fimExclusivo
    );
}
