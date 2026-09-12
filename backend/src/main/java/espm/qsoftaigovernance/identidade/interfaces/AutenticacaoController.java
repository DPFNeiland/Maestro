package espm.qsoftaigovernance.identidade.interfaces;

import espm.qsoftaigovernance.identidade.application.AutenticacaoUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Objects;

/** Endpoints públicos do ciclo de autenticação usado pelo frontend. */
@RestController
public class AutenticacaoController {

    private final AutenticacaoUseCase autenticacao;

    public AutenticacaoController(AutenticacaoUseCase autenticacao) {
        this.autenticacao = Objects.requireNonNull(autenticacao);
    }

    @PostMapping(value = "/api/login", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        var sessao = autenticacao.autenticar(new AutenticacaoUseCase.Credenciais(request.email(), request.password()));
        return resposta(sessao);
    }

    @PostMapping(value = "/api/refresh", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TokenResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return resposta(autenticacao.renovar(request.refreshToken()));
    }

    @PostMapping(value = "/api/logout", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshRequest request) {
        autenticacao.encerrar(request.refreshToken());
        return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
    }

    private static ResponseEntity<TokenResponse> resposta(AutenticacaoUseCase.Sessao sessao) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new TokenResponse(
                        sessao.accessToken(),
                        sessao.refreshToken(),
                        "Bearer",
                        sessao.accessTokenExpiresAt(),
                        sessao.refreshTokenExpiresAt()
                ));
    }

    public record LoginRequest(
            @NotBlank @Email @Size(max = 320) String email,
            @NotBlank @Size(max = 256) String password
    ) {
    }

    public record RefreshRequest(@NotBlank @Size(max = 512) String refreshToken) {
    }

    public record TokenResponse(
            String accessToken,
            String refreshToken,
            String tokenType,
            Instant accessTokenExpiresAt,
            Instant refreshTokenExpiresAt
    ) {
    }
}
