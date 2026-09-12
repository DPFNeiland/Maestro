package espm.qsoftaigovernance.identidade.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioAutenticacaoSpringDataRepository
        extends JpaRepository<UsuarioAutenticacaoJpaEntity, String> {

    Optional<UsuarioAutenticacaoJpaEntity> findByEmailNormalizado(String emailNormalizado);
}
