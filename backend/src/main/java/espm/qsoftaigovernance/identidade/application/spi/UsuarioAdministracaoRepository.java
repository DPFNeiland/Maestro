package espm.qsoftaigovernance.identidade.application.spi;

import espm.qsoftaigovernance.identidade.application.PapelAcesso;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UsuarioAdministracaoRepository {

    Usuario criar(
            String id,
            String empresaId,
            String nomeCompleto,
            String emailNormalizado,
            String senha,
            boolean ativo,
            PapelAcesso perfil
    );

    Usuario atualizar(
            String id,
            String empresaId,
            String nomeCompleto,
            String emailNormalizado,
            String senha,
            boolean ativo,
            PapelAcesso perfil
    );

    Optional<Usuario> consultar(String empresaId, String id);

    void alterarStatus(String empresaId, String id, boolean ativo);

    void redefinirSenha(String empresaId, String id, String senha);

    List<Usuario> consultarTodos(String empresaId, Collection<String> ids);

    Usuario alterarPerfil(String empresaId, String id, PapelAcesso perfil);

    void revogarRefreshTokens(String id, Instant revogadoEm);

    record Usuario(
            String id, String empresaId, String nomeCompleto, String email, boolean ativo, PapelAcesso perfil
    ) {
    }
}
