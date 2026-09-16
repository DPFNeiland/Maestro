package espm.qsoftaigovernance.identidade.infrastructure.persistence;

import espm.qsoftaigovernance.identidade.application.PapelAcesso;
import espm.qsoftaigovernance.identidade.application.UsuarioDuplicadoException;
import espm.qsoftaigovernance.identidade.application.UsuarioNaoEncontradoException;
import espm.qsoftaigovernance.identidade.application.spi.UsuarioAdministracaoRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public class UsuarioAdministracaoRepositoryJpa implements UsuarioAdministracaoRepository {

    private final UsuarioAutenticacaoSpringDataRepository usuarios;
    private final RefreshTokenSpringDataRepository refreshTokens;
    private final PasswordEncoder passwordEncoder;
    private final JdbcClient jdbc;

    public UsuarioAdministracaoRepositoryJpa(
            UsuarioAutenticacaoSpringDataRepository usuarios,
            RefreshTokenSpringDataRepository refreshTokens,
            PasswordEncoder passwordEncoder,
            JdbcClient jdbc
    ) {
        this.usuarios = usuarios;
        this.refreshTokens = refreshTokens;
        this.passwordEncoder = passwordEncoder;
        this.jdbc = jdbc;
    }

    @Override
    public Usuario criar(
            String id,
            String empresaId,
            String nomeCompleto,
            String emailNormalizado,
            String senha,
            boolean ativo,
            PapelAcesso perfil
    ) {
        if (usuarios.existsById(id) || usuarios.findByEmailNormalizado(emailNormalizado).isPresent()) {
            throw new UsuarioDuplicadoException();
        }
        try {
            return mapear(usuarios.saveAndFlush(new UsuarioAutenticacaoJpaEntity(
                    id, empresaId, nomeCompleto, emailNormalizado, passwordEncoder.encode(senha), ativo, perfil
            )));
        } catch (DataIntegrityViolationException exception) {
            throw new UsuarioDuplicadoException(exception);
        }
    }

    @Override
    public Usuario atualizar(
            String id,
            String empresaId,
            String nomeCompleto,
            String emailNormalizado,
            String senha,
            boolean ativo,
            PapelAcesso perfil
    ) {
        var usuario = usuarios.findByIdAndEmpresaId(id, empresaId).orElseThrow(UsuarioNaoEncontradoException::new);
        usuarios.findByEmailNormalizado(emailNormalizado)
                .filter(outro -> !outro.getId().equals(id))
                .ifPresent(outro -> {
                    throw new UsuarioDuplicadoException();
                });
        usuario.atualizarCadastro(
                nomeCompleto,
                emailNormalizado,
                senha == null ? null : passwordEncoder.encode(senha),
                ativo,
                perfil
        );
        try {
            return mapear(usuarios.saveAndFlush(usuario));
        } catch (DataIntegrityViolationException exception) {
            throw new UsuarioDuplicadoException(exception);
        }
    }

    @Override
    public Optional<Usuario> consultar(String empresaId, String id) {
        return usuarios.findByIdAndEmpresaId(id, empresaId).map(UsuarioAdministracaoRepositoryJpa::mapear);
    }

    @Override
    public void alterarStatus(String empresaId, String id, boolean ativo) {
        var usuario = usuarios.findByIdAndEmpresaId(id, empresaId).orElseThrow(UsuarioNaoEncontradoException::new);
        usuario.atualizarCadastro(
                usuario.getNomeCompleto(), usuario.getEmailNormalizado(), null, ativo, usuario.getPapel()
        );
        usuarios.saveAndFlush(usuario);
        jdbc.sql("UPDATE employees SET active = :ativo WHERE employee_id = :id AND company_id = :empresaId")
                .param("ativo", ativo)
                .param("id", id)
                .param("empresaId", empresaId)
                .update();
    }

    @Override
    public void redefinirSenha(String empresaId, String id, String senha) {
        var usuario = usuarios.findByIdAndEmpresaId(id, empresaId).orElseThrow(UsuarioNaoEncontradoException::new);
        usuario.atualizarCadastro(
                usuario.getNomeCompleto(), usuario.getEmailNormalizado(), passwordEncoder.encode(senha),
                usuario.isAtivo(), usuario.getPapel()
        );
        usuarios.saveAndFlush(usuario);
    }

    @Override
    public List<Usuario> consultarTodos(String empresaId, Collection<String> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return usuarios.findAllByEmpresaIdAndIdIn(empresaId, ids).stream()
                .map(UsuarioAdministracaoRepositoryJpa::mapear)
                .toList();
    }

    @Override
    public Usuario alterarPerfil(String empresaId, String id, PapelAcesso perfil) {
        var usuario = usuarios.findByIdAndEmpresaId(id, empresaId).orElseThrow(UsuarioNaoEncontradoException::new);
        usuario.atualizarPapel(perfil);
        return mapear(usuarios.saveAndFlush(usuario));
    }

    @Override
    public void revogarRefreshTokens(String id, Instant revogadoEm) {
        refreshTokens.revogarTodosDoUsuario(id, revogadoEm);
    }

    private static Usuario mapear(UsuarioAutenticacaoJpaEntity usuario) {
        return new Usuario(
                usuario.getId(), usuario.getEmpresaId(), usuario.getNomeCompleto(), usuario.getEmailNormalizado(),
                usuario.isAtivo(), usuario.getPapel()
        );
    }
}
