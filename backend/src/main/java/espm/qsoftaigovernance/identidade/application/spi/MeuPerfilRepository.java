package espm.qsoftaigovernance.identidade.application.spi;

import espm.qsoftaigovernance.identidade.application.GerenciarMeuPerfilUseCase;

import java.time.Instant;
import java.util.Optional;

public interface MeuPerfilRepository {

    Optional<PerfilPersistido> consultar(String usuarioId);

    GerenciarMeuPerfilUseCase.Perfil atualizarApresentacao(
            String usuarioId, String nomePreferencia, String avatarDataUrl
    );

    void alterarSenha(String usuarioId, String novaSenha, Instant revogadoEm);

    record PerfilPersistido(GerenciarMeuPerfilUseCase.Perfil perfil, String senhaHash) {
    }
}
