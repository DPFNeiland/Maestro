package espm.qsoftaigovernance.identidade.infrastructure.persistence;

import espm.qsoftaigovernance.identidade.application.spi.AutenticacaoRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Adaptador JPA do estado necessário ao ciclo de autenticação. */
@Repository
public class AutenticacaoRepositoryJpa implements AutenticacaoRepository {

    private final UsuarioAutenticacaoSpringDataRepository usuarios;
    private final RefreshTokenSpringDataRepository refreshTokens;
    private final EntityManager entityManager;

    public AutenticacaoRepositoryJpa(
            UsuarioAutenticacaoSpringDataRepository usuarios,
            RefreshTokenSpringDataRepository refreshTokens,
            EntityManager entityManager
    ) {
        this.usuarios = Objects.requireNonNull(usuarios);
        this.refreshTokens = Objects.requireNonNull(refreshTokens);
        this.entityManager = Objects.requireNonNull(entityManager);
    }

    @Override
    public Optional<Usuario> buscarUsuarioPorEmail(String emailNormalizado) {
        return usuarios.findByEmailNormalizado(emailNormalizado).map(AutenticacaoRepositoryJpa::mapearUsuario);
    }

    @Override
    public Optional<RefreshToken> buscarRefreshTokenParaAtualizacao(String tokenHash) {
        return refreshTokens.buscarPorHashParaAtualizacao(tokenHash).map(token -> new RefreshToken(
                token.getId(),
                mapearUsuario(token.getUsuario()),
                token.getExpiraEm(),
                token.getRevogadoEm()
        ));
    }

    @Override
    public void salvarRefreshToken(
            UUID id,
            String usuarioId,
            String tokenHash,
            Instant criadoEm,
            Instant expiraEm
    ) {
        refreshTokens.save(new RefreshTokenJpaEntity(
                id,
                entityManager.getReference(UsuarioAutenticacaoJpaEntity.class, usuarioId),
                tokenHash,
                criadoEm,
                expiraEm
        ));
    }

    @Override
    public void revogarRefreshToken(UUID id, Instant revogadoEm) {
        refreshTokens.findById(id).orElseThrow().revogar(revogadoEm);
    }

    private static Usuario mapearUsuario(UsuarioAutenticacaoJpaEntity usuario) {
        return new Usuario(usuario.getId(), usuario.getEmpresaId(), usuario.getSenhaHash(), usuario.isAtivo());
    }
}
