package espm.qsoftaigovernance.identidade.application.spi;

import espm.qsoftaigovernance.identidade.application.PapelAcesso;

import java.util.Optional;

public interface UsuarioAdministracaoRepository {

    Usuario criar(
            String id,
            String empresaId,
            String emailNormalizado,
            String senha,
            boolean ativo,
            PapelAcesso perfil
    );

    Usuario atualizar(
            String id,
            String empresaId,
            String emailNormalizado,
            String senha,
            boolean ativo,
            PapelAcesso perfil
    );

    Optional<Usuario> consultar(String empresaId, String id);

    record Usuario(String id, String empresaId, String email, boolean ativo, PapelAcesso perfil) {
    }
}
