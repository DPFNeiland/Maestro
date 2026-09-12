package espm.qsoftaigovernance.identidade.application;

import java.time.Instant;

/** Casos de uso públicos do ciclo de autenticação do MVP. */
public interface AutenticacaoUseCase {

    Sessao autenticar(Credenciais credenciais);

    Sessao renovar(String refreshToken);

    void encerrar(String refreshToken);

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
