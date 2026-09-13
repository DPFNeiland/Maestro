package espm.qsoftaigovernance.identidade.application.spi;

import espm.qsoftaigovernance.identidade.application.PapelAcesso;

import java.time.Instant;

/** Porta criptográfica para emissão de JWT e proteção de refresh tokens. */
public interface TokenProvider {

    AccessToken emitirAccessToken(String usuarioId, String empresaId, PapelAcesso papel, Instant emitidoEm);

    RefreshToken gerarRefreshToken(Instant emitidoEm);

    String calcularHashRefreshToken(String refreshToken);

    record AccessToken(String valor, Instant expiraEm) {
    }

    record RefreshToken(String valor, String hash, Instant expiraEm) {
    }
}
