package espm.qsoftaigovernance.identidade.application.internal;

import espm.qsoftaigovernance.identidade.application.AutenticacaoInvalidaException;
import espm.qsoftaigovernance.identidade.application.AutenticacaoUseCase;
import espm.qsoftaigovernance.identidade.application.spi.AutenticacaoRepository;
import espm.qsoftaigovernance.identidade.application.spi.TokenProvider;
import espm.qsoftaigovernance.identidade.application.spi.VerificadorSenha;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

import static espm.qsoftaigovernance.identidade.application.spi.AutenticacaoRepository.ResultadoLogin.BLOCKED;
import static espm.qsoftaigovernance.identidade.application.spi.AutenticacaoRepository.ResultadoLogin.FAILURE;
import static espm.qsoftaigovernance.identidade.application.spi.AutenticacaoRepository.ResultadoLogin.SUCCESS;

/** Coordena login, rotação de refresh token e encerramento de sessão. */
@Service
public class AutenticacaoService implements AutenticacaoUseCase {

    private static final int MAX_TENTATIVAS = 5;
    private static final int MAX_SENHA_BYTES = 72;
    private static final Duration JANELA_TENTATIVAS = Duration.ofMinutes(15);
    private static final Duration DURACAO_BLOQUEIO = Duration.ofMinutes(15);
    private static final String SENHA_COMPARACAO_INVALIDA = "credencial-fora-do-contrato";

    private final AutenticacaoRepository repository;
    private final TokenProvider tokenProvider;
    private final VerificadorSenha verificadorSenha;
    private final Clock clock;

    public AutenticacaoService(
            AutenticacaoRepository repository,
            TokenProvider tokenProvider,
            VerificadorSenha verificadorSenha,
            Clock clock
    ) {
        this.repository = Objects.requireNonNull(repository);
        this.tokenProvider = Objects.requireNonNull(tokenProvider);
        this.verificadorSenha = Objects.requireNonNull(verificadorSenha);
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    @Transactional(noRollbackFor = AutenticacaoInvalidaException.class)
    public Sessao autenticar(Credenciais credenciais) {
        if (credenciais == null || credenciais.email() == null || credenciais.senha() == null) {
            throw new AutenticacaoInvalidaException();
        }

        var emailNormalizado = normalizarEmail(credenciais.email());
        var agora = clock.instant();
        var usuario = repository.buscarUsuarioPorEmailParaAtualizacao(emailNormalizado);

        if (usuario.filter(conta -> conta.estaBloqueadoEm(agora)).isPresent()) {
            repository.registrarEventoLogin(UUID.randomUUID(), usuario.orElseThrow().id(),
                    emailNormalizado, BLOCKED, agora);
            throw new AutenticacaoInvalidaException();
        }

        var senhaDentroDoLimite = credenciais.senha().getBytes(StandardCharsets.UTF_8).length <= MAX_SENHA_BYTES;
        var senhaValida = verificadorSenha.corresponde(
                senhaDentroDoLimite ? credenciais.senha() : SENHA_COMPARACAO_INVALIDA,
                usuario.map(AutenticacaoRepository.Usuario::senhaHash).orElse(null)
        );

        if (usuario.isEmpty() || !usuario.orElseThrow().ativo() || !senhaValida || !senhaDentroDoLimite) {
            usuario.filter(AutenticacaoRepository.Usuario::ativo)
                    .ifPresent(conta -> registrarFalha(conta, agora));
            repository.registrarEventoLogin(UUID.randomUUID(), usuario.map(AutenticacaoRepository.Usuario::id)
                    .orElse(null), emailNormalizado, FAILURE, agora);
            throw new AutenticacaoInvalidaException();
        }

        repository.limparProtecaoLogin(usuario.orElseThrow().id());
        repository.registrarEventoLogin(UUID.randomUUID(), usuario.orElseThrow().id(),
                emailNormalizado, SUCCESS, agora);
        return criarSessao(usuario.orElseThrow(), agora);
    }

    @Override
    @Transactional
    public Sessao renovar(String refreshToken) {
        var hash = calcularHash(refreshToken);
        var agora = clock.instant();
        var tokenAtual = repository.buscarRefreshTokenParaAtualizacao(hash)
                .filter(token -> token.estaAtivoEm(agora) && token.usuario().ativo())
                .orElseThrow(AutenticacaoInvalidaException::new);

        repository.revogarRefreshToken(tokenAtual.id(), agora);
        return criarSessao(tokenAtual.usuario(), agora);
    }

    @Override
    @Transactional
    public void encerrar(String refreshToken) {
        var hash = calcularHash(refreshToken);
        repository.buscarRefreshTokenParaAtualizacao(hash)
                .filter(token -> token.revogadoEm() == null)
                .ifPresent(token -> repository.revogarRefreshToken(token.id(), clock.instant()));
    }

    private Sessao criarSessao(AutenticacaoRepository.Usuario usuario, java.time.Instant agora) {
        var accessToken = tokenProvider.emitirAccessToken(usuario.id(), usuario.empresaId(), usuario.papel(), agora);
        var refreshToken = tokenProvider.gerarRefreshToken(agora);

        repository.salvarRefreshToken(
                UUID.randomUUID(),
                usuario.id(),
                refreshToken.hash(),
                agora,
                refreshToken.expiraEm()
        );

        return new Sessao(
                accessToken.valor(),
                refreshToken.valor(),
                accessToken.expiraEm(),
                refreshToken.expiraEm()
        );
    }

    private String calcularHash(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank() || refreshToken.length() > 512) {
            throw new AutenticacaoInvalidaException();
        }
        return tokenProvider.calcularHashRefreshToken(refreshToken);
    }

    private static String normalizarEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private void registrarFalha(AutenticacaoRepository.Usuario usuario, java.time.Instant agora) {
        var dentroDaJanela = usuario.janelaFalhasIniciadaEm() != null
                && agora.isBefore(usuario.janelaFalhasIniciadaEm().plus(JANELA_TENTATIVAS));
        var inicioJanela = dentroDaJanela ? usuario.janelaFalhasIniciadaEm() : agora;
        var tentativas = dentroDaJanela ? usuario.tentativasFalhas() + 1 : 1;
        var bloqueadoAte = tentativas >= MAX_TENTATIVAS ? agora.plus(DURACAO_BLOQUEIO) : null;
        repository.atualizarProtecaoLogin(usuario.id(), tentativas, inicioJanela, bloqueadoAte);
    }
}
