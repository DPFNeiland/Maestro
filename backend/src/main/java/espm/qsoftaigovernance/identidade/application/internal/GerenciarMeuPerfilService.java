package espm.qsoftaigovernance.identidade.application.internal;

import espm.qsoftaigovernance.identidade.application.DadosUsuarioInvalidosException;
import espm.qsoftaigovernance.identidade.application.GerenciarMeuPerfilUseCase;
import espm.qsoftaigovernance.identidade.application.SenhaAtualIncorretaException;
import espm.qsoftaigovernance.identidade.application.UsuarioNaoEncontradoException;
import espm.qsoftaigovernance.identidade.application.spi.MeuPerfilRepository;
import espm.qsoftaigovernance.identidade.application.spi.VerificadorSenha;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Base64;
import java.util.regex.Pattern;

@Service
public class GerenciarMeuPerfilService implements GerenciarMeuPerfilUseCase {

    private static final int MAX_AVATAR_BYTES = 1_048_576;
    private static final Pattern AVATAR = Pattern.compile("^data:image/(png|jpeg|webp);base64,([A-Za-z0-9+/=\\r\\n]+)$");

    private final MeuPerfilRepository repository;
    private final VerificadorSenha verificadorSenha;
    private final Clock clock;

    public GerenciarMeuPerfilService(MeuPerfilRepository repository, VerificadorSenha verificadorSenha, Clock clock) {
        this.repository = repository;
        this.verificadorSenha = verificadorSenha;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public Perfil consultar(String usuarioId) {
        return persistido(usuarioId).perfil();
    }

    @Override
    @Transactional
    public Perfil atualizarApresentacao(String usuarioId, AtualizarApresentacao comando) {
        if (comando == null) throw invalido("Os dados do perfil são obrigatórios");
        persistido(usuarioId);
        return repository.atualizarApresentacao(
                usuarioId, nomePreferencia(comando.nomePreferencia()), avatar(comando.avatarDataUrl())
        );
    }

    @Override
    @Transactional
    public void alterarSenha(String usuarioId, AlterarSenha comando) {
        if (comando == null) throw invalido("Os dados da senha são obrigatórios");
        var atual = senha(comando.senhaAtual(), "senha atual");
        var nova = senha(comando.novaSenha(), "nova senha");
        var persistido = persistido(usuarioId);
        if (!verificadorSenha.corresponde(atual, persistido.senhaHash())) {
            throw new SenhaAtualIncorretaException();
        }
        if (verificadorSenha.corresponde(nova, persistido.senhaHash())) {
            throw invalido("A nova senha deve ser diferente da senha atual");
        }
        repository.alterarSenha(usuarioId, nova, clock.instant());
    }

    private MeuPerfilRepository.PerfilPersistido persistido(String usuarioId) {
        if (usuarioId == null || usuarioId.isBlank()) throw new UsuarioNaoEncontradoException();
        return repository.consultar(usuarioId).orElseThrow(UsuarioNaoEncontradoException::new);
    }

    private static String nomePreferencia(String valor) {
        if (valor == null || valor.isBlank()) return null;
        var normalizado = valor.strip();
        if (normalizado.length() > 100) throw invalido("O nome de preferência excede 100 caracteres");
        return normalizado;
    }

    private static String avatar(String valor) {
        if (valor == null || valor.isBlank()) return null;
        if (valor.length() > 1_500_000) throw invalido("A imagem de perfil excede o tamanho permitido");
        var resultado = AVATAR.matcher(valor);
        if (!resultado.matches()) throw invalido("Use uma imagem PNG, JPEG ou WebP válida");
        try {
            if (Base64.getMimeDecoder().decode(resultado.group(2)).length > MAX_AVATAR_BYTES) {
                throw invalido("A imagem de perfil deve possuir no máximo 1 MB");
            }
        } catch (IllegalArgumentException exception) {
            throw invalido("A imagem de perfil é inválida");
        }
        return valor;
    }

    private static String senha(String valor, String campo) {
        if (valor == null || valor.isBlank()) throw invalido("A " + campo + " é obrigatória");
        var bytes = valor.getBytes(StandardCharsets.UTF_8).length;
        if (bytes < 12 || bytes > 72) throw invalido("A " + campo + " deve possuir entre 12 e 72 bytes");
        return valor;
    }

    private static DadosUsuarioInvalidosException invalido(String mensagem) {
        return new DadosUsuarioInvalidosException(mensagem);
    }
}
