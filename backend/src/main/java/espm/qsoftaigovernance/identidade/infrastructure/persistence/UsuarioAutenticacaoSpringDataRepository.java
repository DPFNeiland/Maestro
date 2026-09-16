package espm.qsoftaigovernance.identidade.infrastructure.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UsuarioAutenticacaoSpringDataRepository
        extends JpaRepository<UsuarioAutenticacaoJpaEntity, String> {

    Optional<UsuarioAutenticacaoJpaEntity> findByEmailNormalizado(String emailNormalizado);

    Optional<UsuarioAutenticacaoJpaEntity> findByIdAndEmpresaId(String id, String empresaId);

    List<UsuarioAutenticacaoJpaEntity> findAllByEmpresaIdAndIdIn(String empresaId, Collection<String> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT usuario FROM UsuarioAutenticacaoJpaEntity usuario WHERE usuario.emailNormalizado = :email")
    Optional<UsuarioAutenticacaoJpaEntity> buscarPorEmailParaAtualizacao(@Param("email") String emailNormalizado);

    @Query(value = """
            SELECT CASE
                WHEN usuario.access_role = 'PLATFORM_ADMIN' THEN usuario.active
                ELSE usuario.active AND EXISTS (
                    SELECT 1
                    FROM employees colaborador
                    WHERE colaborador.employee_id = usuario.user_id
                      AND colaborador.company_id = usuario.company_id
                      AND colaborador.active = TRUE
                )
            END
            FROM auth_users usuario
            WHERE usuario.user_id = :usuarioId
            """, nativeQuery = true)
    boolean estaEfetivamenteAtivo(@Param("usuarioId") String usuarioId);
}
