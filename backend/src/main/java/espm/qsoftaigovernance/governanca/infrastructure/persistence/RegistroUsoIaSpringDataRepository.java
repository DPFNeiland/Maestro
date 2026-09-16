package espm.qsoftaigovernance.governanca.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

/** Acesso Spring Data restrito ao adaptador de persistência do módulo. */
public interface RegistroUsoIaSpringDataRepository
        extends JpaRepository<RegistroUsoIaJpaEntity, String> {

    @EntityGraph(attributePaths = {"ferramenta", "modelo"})
    Optional<RegistroUsoIaJpaEntity> findByIdAndEmpresaId(String id, String empresaId);

    @Query(value = """
            SELECT registro
            FROM RegistroUsoIaJpaEntity registro
            JOIN FETCH registro.ferramenta
            JOIN FETCH registro.modelo
            WHERE registro.empresaId = :empresaId
              AND registro.ocorridoEm >= :inicioInclusivo
              AND registro.ocorridoEm < :fimExclusivo
            ORDER BY registro.ocorridoEm, registro.id
            """, countQuery = """
            SELECT COUNT(registro)
            FROM RegistroUsoIaJpaEntity registro
            WHERE registro.empresaId = :empresaId
              AND registro.ocorridoEm >= :inicioInclusivo
              AND registro.ocorridoEm < :fimExclusivo
            """)
    Page<RegistroUsoIaJpaEntity> buscarPorEmpresaEPeriodo(
            @Param("empresaId") String empresaId,
            @Param("inicioInclusivo") LocalDateTime inicioInclusivo,
            @Param("fimExclusivo") LocalDateTime fimExclusivo,
            Pageable pageable
    );

    @Query(value = """
            SELECT registro
            FROM RegistroUsoIaJpaEntity registro
            JOIN FETCH registro.ferramenta
            JOIN FETCH registro.modelo
            WHERE registro.empresaId = :empresaId
              AND registro.departamentoId = :departamentoId
              AND registro.colaboradorId = :funcionarioId
              AND registro.ocorridoEm >= :inicioInclusivo
              AND registro.ocorridoEm < :fimExclusivo
            ORDER BY registro.ocorridoEm, registro.id
            """, countQuery = """
            SELECT COUNT(registro)
            FROM RegistroUsoIaJpaEntity registro
            WHERE registro.empresaId = :empresaId
              AND registro.departamentoId = :departamentoId
              AND registro.colaboradorId = :funcionarioId
              AND registro.ocorridoEm >= :inicioInclusivo
              AND registro.ocorridoEm < :fimExclusivo
            """)
    Page<RegistroUsoIaJpaEntity> buscarPorFuncionarioEDepartamento(
            @Param("empresaId") String empresaId,
            @Param("departamentoId") String departamentoId,
            @Param("funcionarioId") String funcionarioId,
            @Param("inicioInclusivo") LocalDateTime inicioInclusivo,
            @Param("fimExclusivo") LocalDateTime fimExclusivo,
            Pageable pageable
    );
}
