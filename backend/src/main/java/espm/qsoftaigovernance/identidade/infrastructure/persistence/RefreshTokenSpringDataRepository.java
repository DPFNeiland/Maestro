package espm.qsoftaigovernance.identidade.infrastructure.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;
import java.time.Instant;

public interface RefreshTokenSpringDataRepository extends JpaRepository<RefreshTokenJpaEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT token FROM RefreshTokenJpaEntity token JOIN FETCH token.usuario WHERE token.tokenHash = :hash")
    Optional<RefreshTokenJpaEntity> buscarPorHashParaAtualizacao(@Param("hash") String hash);

    @Modifying
    @Query("""
            UPDATE RefreshTokenJpaEntity token
            SET token.revogadoEm = :instante
            WHERE token.usuario.id = :usuarioId AND token.revogadoEm IS NULL
            """)
    int revogarTodosDoUsuario(@Param("usuarioId") String usuarioId, @Param("instante") Instant instante);
}
