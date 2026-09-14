package espm.qsoftaigovernance.organizacao.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ColaboradorSpringDataRepository extends JpaRepository<ColaboradorJpaEntity, String> {

    Optional<ColaboradorJpaEntity> findByIdAndEmpresa_Id(String id, String empresaId);

    @Modifying
    @Query("""
            UPDATE ColaboradorJpaEntity colaborador
            SET colaborador.cargo = :nome
            WHERE colaborador.empresa.id = :empresaId
              AND colaborador.cargoReferencia.id = :cargoId
            """)
    void atualizarNomeCargoLegado(
            @Param("empresaId") String empresaId,
            @Param("cargoId") String cargoId,
            @Param("nome") String nome
    );
}
