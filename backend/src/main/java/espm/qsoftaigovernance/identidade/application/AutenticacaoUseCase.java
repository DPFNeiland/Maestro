package espm.qsoftaigovernance.identidade.application;

import java.time.Instant;

/** Casos de uso públicos do ciclo de autenticação do MVP. */
public interface AutenticacaoUseCase {

    Sessao autenticar(Credenciais credenciais, String origem);

    Sessao renovar(String refreshToken, String origem);

    void encerrar(String refreshToken, String origem);

    record Credenciais(String email, String senha) {
    }

    record Sessao(
            String accessToken,
            String refreshToken,
            Instant accessTokenExpiresAt,
            Instant refreshTokenExpiresAt
    ) {
    }
}
