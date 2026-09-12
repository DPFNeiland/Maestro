package espm.qsoftaigovernance.identidade.application.spi;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Porta de persistência de usuários e sessões renováveis. */
public interface AutenticacaoRepository {

    Optional<Usuario> buscarUsuarioPorEmail(String emailNormalizado);

    Optional<RefreshToken> buscarRefreshTokenParaAtualizacao(String tokenHash);

    void salvarRefreshToken(UUID id, String usuarioId, String tokenHash, Instant criadoEm, Instant expiraEm);

    void revogarRefreshToken(UUID id, Instant revogadoEm);

    record Usuario(String id, String empresaId, String senhaHash, boolean ativo) {
    }

    record RefreshToken(UUID id, Usuario usuario, Instant expiraEm, Instant revogadoEm) {

        public boolean estaAtivoEm(Instant instante) {
            return revogadoEm == null && expiraEm.isAfter(instante);
        }
    }
}
