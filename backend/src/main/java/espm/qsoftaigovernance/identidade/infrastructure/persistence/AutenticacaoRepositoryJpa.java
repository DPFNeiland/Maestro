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
    public Optional<Usuario> buscarUsuarioPorEmailParaAtualizacao(String emailNormalizado) {
        return usuarios.buscarPorEmailParaAtualizacao(emailNormalizado).map(this::mapearUsuario);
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

    @Override
    public void atualizarProtecaoLogin(
            String usuarioId,
            int tentativasFalhas,
            Instant janelaFalhasIniciadaEm,
            Instant bloqueadoAte
    ) {
        usuarios.findById(usuarioId).orElseThrow()
                .atualizarProtecaoLogin(tentativasFalhas, janelaFalhasIniciadaEm, bloqueadoAte);
    }

    @Override
    public void limparProtecaoLogin(String usuarioId) {
        usuarios.findById(usuarioId).orElseThrow().limparProtecaoLogin();
    }

    @Override
    public void registrarEventoLogin(
            UUID id,
            String usuarioId,
            String emailNormalizado,
            ResultadoLogin resultado,
            Instant ocorridoEm
    ) {
        entityManager.persist(new EventoLoginJpaEntity(id, usuarioId, emailNormalizado, resultado, ocorridoEm));
    }

    private Usuario mapearUsuario(UsuarioAutenticacaoJpaEntity usuario) {
        return new Usuario(
                usuario.getId(),
                usuario.getEmpresaId(),
                usuario.getSenhaHash(),
                usuarios.estaEfetivamenteAtivo(usuario.getId()),
                usuario.getPapel(),
                usuario.getTentativasFalhas(),
                usuario.getJanelaFalhasIniciadaEm(),
                usuario.getBloqueadoAte()
        );
    }
}
