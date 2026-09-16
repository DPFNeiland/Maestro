package espm.qsoftaigovernance.identidade.application.internal;

import espm.qsoftaigovernance.identidade.application.AdministrarUsuarioUseCase;
import espm.qsoftaigovernance.identidade.application.DadosUsuarioInvalidosException;
import espm.qsoftaigovernance.identidade.application.PapelAcesso;
import espm.qsoftaigovernance.identidade.application.UsuarioNaoEncontradoException;
import espm.qsoftaigovernance.identidade.application.spi.UsuarioAdministracaoRepository;
import espm.qsoftaigovernance.organizacao.application.EstruturaOrganizacionalUseCase;
import espm.qsoftaigovernance.organizacao.application.GerenciaOrganizacionalUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Locale;
import java.util.Optional;

@Service
public class AdministrarUsuarioService implements AdministrarUsuarioUseCase {

    private static final int MIN_SENHA_BYTES = 12;
    private static final int MAX_SENHA_BYTES = 72;

    private final EstruturaOrganizacionalUseCase organizacao;
    private final GerenciaOrganizacionalUseCase gerencia;
    private final UsuarioAdministracaoRepository usuarios;
    private final Clock clock;

    public AdministrarUsuarioService(
            EstruturaOrganizacionalUseCase organizacao,
            GerenciaOrganizacionalUseCase gerencia,
            UsuarioAdministracaoRepository usuarios,
            Clock clock
    ) {
        this.organizacao = organizacao;
        this.gerencia = gerencia;
        this.usuarios = usuarios;
        this.clock = clock;
    }

    @Override
    @Transactional
    public UsuarioDetalhe cadastrar(CadastrarUsuario comando) {
        if (comando == null) {
            throw invalido("Os dados do usuário são obrigatórios");
        }
        validarPerfilCadastro(comando.perfil());
        var email = email(comando.email());
        var senha = senhaObrigatoria(comando.senha());
        var colaborador = organizacao.cadastrarColaborador(
                comando.empresaId(),
                new EstruturaOrganizacionalUseCase.ColaboradorEntrada(
                        comando.id(), comando.departamentoId(), comando.cargoId(), comando.senioridade(),
                        comando.dataContratacao(), comando.centroCusto(), comando.ativo()
                )
        );
        var usuario = usuarios.criar(
                colaborador.id(), colaborador.empresa().id(), email, senha, comando.ativo(), comando.perfil()
        );
        return detalhar(usuario, colaborador);
    }

    @Override
    @Transactional
    public UsuarioDetalhe atualizar(String empresaId, String usuarioId, AtualizarUsuario comando) {
        if (comando == null) {
            throw invalido("Os dados do usuário são obrigatórios");
        }
        var existente = usuarios.consultar(empresaId, usuarioId)
                .orElseThrow(UsuarioNaoEncontradoException::new);
        validarPerfilAtualizacao(existente.perfil(), comando.perfil());
        if (existente.perfil() == PapelAcesso.MANAGER) {
            var atual = organizacao.consultarColaborador(empresaId, usuarioId)
                    .orElseThrow(UsuarioNaoEncontradoException::new);
            if (!atual.departamento().id().equals(comando.departamentoId())) {
                throw invalido("A transferência de gerente deve usar o endpoint específico de gerência");
            }
            if (!comando.ativo()) {
                gerencia.removerCondicaoPrincipal(empresaId, usuarioId);
            }
        }
        var colaborador = organizacao.atualizarColaborador(
                empresaId,
                usuarioId,
                new EstruturaOrganizacionalUseCase.ColaboradorAlteracao(
                        comando.departamentoId(), comando.cargoId(), comando.senioridade(),
                        comando.dataContratacao(), comando.centroCusto(), comando.ativo()
                )
        );
        var usuario = usuarios.atualizar(
                colaborador.id(), colaborador.empresa().id(), email(comando.email()),
                senhaOpcional(comando.senha()), comando.ativo(), comando.perfil()
        );
        usuarios.revogarRefreshTokens(usuario.id(), clock.instant());
        return detalhar(usuario, colaborador);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UsuarioDetalhe> consultar(String empresaId, String usuarioId) {
        var colaborador = organizacao.consultarColaborador(empresaId, usuarioId);
        var usuario = usuarios.consultar(empresaId, usuarioId);
        if (colaborador.isEmpty() && usuario.isEmpty()) {
            return Optional.empty();
        }
        if (colaborador.isEmpty() || usuario.isEmpty()) {
            throw new UsuarioNaoEncontradoException();
        }
        return Optional.of(detalhar(usuario.orElseThrow(), colaborador.orElseThrow()));
    }

    private static UsuarioDetalhe detalhar(
            UsuarioAdministracaoRepository.Usuario usuario,
            EstruturaOrganizacionalUseCase.Colaborador colaborador
    ) {
        return new UsuarioDetalhe(
                usuario.id(), usuario.email(), colaborador.empresa(), colaborador.departamento(), colaborador.cargo(),
                colaborador.senioridade(), colaborador.dataContratacao(), colaborador.centroCusto(),
                usuario.perfil(), usuario.ativo()
        );
    }

    private static String email(String valor) {
        if (valor == null || valor.isBlank()) {
            throw invalido("O e-mail é obrigatório");
        }
        var normalizado = valor.strip().toLowerCase(Locale.ROOT);
        if (normalizado.length() > 320 || !normalizado.contains("@")) {
            throw invalido("O e-mail é inválido");
        }
        return normalizado;
    }

    private static String senhaObrigatoria(String valor) {
        if (valor == null || valor.isBlank()) {
            throw invalido("A senha é obrigatória");
        }
        return validarSenha(valor);
    }

    private static String senhaOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : validarSenha(valor);
    }

    private static String validarSenha(String valor) {
        var tamanho = valor.getBytes(StandardCharsets.UTF_8).length;
        if (tamanho < MIN_SENHA_BYTES || tamanho > MAX_SENHA_BYTES) {
            throw invalido("A senha deve possuir entre 12 e 72 bytes");
        }
        return valor;
    }

    private static void validarPerfilCadastro(PapelAcesso perfil) {
        if (perfil == null) {
            throw invalido("O perfil é obrigatório");
        }
        if (perfil != PapelAcesso.TENANT_USER) {
            throw invalido("O cadastro comum aceita somente TENANT_USER; gerentes devem usar a promoção específica");
        }
    }

    private static void validarPerfilAtualizacao(PapelAcesso perfilAtual, PapelAcesso perfilSolicitado) {
        if (perfilSolicitado == null) {
            throw invalido("O perfil é obrigatório");
        }
        if (perfilAtual == PapelAcesso.MANAGER && perfilSolicitado != PapelAcesso.MANAGER) {
            throw invalido("A despromoção de gerente exige uma operação específica");
        }
        if (perfilAtual != PapelAcesso.MANAGER && perfilSolicitado != PapelAcesso.TENANT_USER) {
            throw invalido("Somente funcionários promovidos podem possuir o perfil MANAGER");
        }
    }

    private static DadosUsuarioInvalidosException invalido(String mensagem) {
        return new DadosUsuarioInvalidosException(mensagem);
    }
}
