package espm.qsoftaigovernance.identidade.application.internal;

import espm.qsoftaigovernance.identidade.application.AutenticacaoInvalidaException;
import espm.qsoftaigovernance.identidade.application.AutenticacaoUseCase;
import espm.qsoftaigovernance.identidade.application.spi.AutenticacaoRepository;
import espm.qsoftaigovernance.identidade.application.spi.TokenProvider;
import espm.qsoftaigovernance.identidade.application.spi.VerificadorSenha;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

/** Coordena login, rotação de refresh token e encerramento de sessão. */
@Service
public class AutenticacaoService implements AutenticacaoUseCase {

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
    @Transactional
    public Sessao autenticar(Credenciais credenciais) {
        if (credenciais == null || credenciais.email() == null || credenciais.senha() == null) {
            throw new AutenticacaoInvalidaException();
        }

        var usuario = repository.buscarUsuarioPorEmail(normalizarEmail(credenciais.email()));
        var senhaValida = verificadorSenha.corresponde(
                credenciais.senha(),
                usuario.map(AutenticacaoRepository.Usuario::senhaHash).orElse(null)
        );

        if (usuario.isEmpty() || !usuario.orElseThrow().ativo() || !senhaValida) {
            throw new AutenticacaoInvalidaException();
        }

        return criarSessao(usuario.orElseThrow());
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
        return criarSessao(tokenAtual.usuario());
    }

    @Override
    @Transactional
    public void encerrar(String refreshToken) {
        var hash = calcularHash(refreshToken);
        repository.buscarRefreshTokenParaAtualizacao(hash)
                .filter(token -> token.revogadoEm() == null)
                .ifPresent(token -> repository.revogarRefreshToken(token.id(), clock.instant()));
    }

    private Sessao criarSessao(AutenticacaoRepository.Usuario usuario) {
        var agora = clock.instant();
        var accessToken = tokenProvider.emitirAccessToken(usuario.id(), usuario.empresaId(), agora);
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
}
