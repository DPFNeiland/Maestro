package espm.qsoftaigovernance.identidade.interfaces;

import espm.qsoftaigovernance.identidade.application.AutenticacaoUseCase;
import espm.qsoftaigovernance.identidade.application.ConsultarAuditoriaAutenticacaoUseCase;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Objects;

/** Endpoints públicos do ciclo de autenticação usado pelo frontend. */
@RestController
@Validated
public class AutenticacaoController {

    private final AutenticacaoUseCase autenticacao;
    private final ConsultarAuditoriaAutenticacaoUseCase auditoria;

    public AutenticacaoController(
            AutenticacaoUseCase autenticacao,
            ConsultarAuditoriaAutenticacaoUseCase auditoria
    ) {
        this.autenticacao = Objects.requireNonNull(autenticacao);
        this.auditoria = Objects.requireNonNull(auditoria);
    }

    @PostMapping(value = "/api/login", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TokenResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        var sessao = autenticacao.autenticar(
                new AutenticacaoUseCase.Credenciais(request.email(), request.password()), origem(httpRequest)
        );
        return resposta(sessao);
    }

    @PostMapping(value = "/api/refresh", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TokenResponse> refresh(
            @Valid @RequestBody RefreshRequest request,
            HttpServletRequest httpRequest
    ) {
        return resposta(autenticacao.renovar(request.refreshToken(), origem(httpRequest)));
    }

    @PostMapping(value = "/api/logout", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> logout(
            @Valid @RequestBody RefreshRequest request,
            HttpServletRequest httpRequest
    ) {
        autenticacao.encerrar(request.refreshToken(), origem(httpRequest));
        return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
    }

    @GetMapping(value = "/api/admin/authentication-events", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ConsultarAuditoriaAutenticacaoUseCase.Pagina> consultarEventos(
            @RequestParam(value = "tenantId", required = false) @Size(max = 64) String tenantId,
            @RequestParam(value = "usuarioId", required = false) @Size(max = 64) String usuarioId,
            @RequestParam(value = "tipo", required = false)
            ConsultarAuditoriaAutenticacaoUseCase.TipoEvento tipo,
            @RequestParam(value = "resultado", required = false)
            ConsultarAuditoriaAutenticacaoUseCase.ResultadoEvento resultado,
            @RequestParam(value = "pagina", defaultValue = "0") @Min(0) int pagina,
            @RequestParam(value = "tamanho", defaultValue = "50") @Min(1) @Max(100) int tamanho
    ) {
        var filtro = new ConsultarAuditoriaAutenticacaoUseCase.Filtro(
                tenantId, usuarioId, tipo, resultado, pagina, tamanho
        );
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(auditoria.consultar(filtro));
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

    private static String origem(HttpServletRequest request) {
        return request.getRemoteAddr();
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
