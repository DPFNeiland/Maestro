package espm.qsoftaigovernance.identidade.interfaces;

import espm.qsoftaigovernance.identidade.application.GerenciarMeuPerfilUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequestMapping("/api/v1/me")
public class MeuPerfilController {

    private final GerenciarMeuPerfilUseCase perfil;

    public MeuPerfilController(GerenciarMeuPerfilUseCase perfil) {
        this.perfil = perfil;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<GerenciarMeuPerfilUseCase.Perfil> consultar(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(perfil.consultar(jwt.getSubject()));
    }

    @PatchMapping(value = "/apresentacao", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<GerenciarMeuPerfilUseCase.Perfil> atualizarApresentacao(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AtualizarApresentacaoRequest request
    ) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(perfil.atualizarApresentacao(
                jwt.getSubject(), new GerenciarMeuPerfilUseCase.AtualizarApresentacao(
                        request.nomePreferencia(), request.avatarDataUrl()
                )
        ));
    }

    @PatchMapping(value = "/senha", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> alterarSenha(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AlterarSenhaRequest request
    ) {
        perfil.alterarSenha(jwt.getSubject(), new GerenciarMeuPerfilUseCase.AlterarSenha(
                request.senhaAtual(), request.novaSenha()
        ));
        return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
    }

    public record AtualizarApresentacaoRequest(
            @Size(max = 100) String nomePreferencia,
            @Size(max = 1_500_000) String avatarDataUrl
    ) {
    }

    public record AlterarSenhaRequest(
            @NotBlank @Size(min = 12, max = 72) String senhaAtual,
            @NotBlank @Size(min = 12, max = 72) String novaSenha
    ) {
    }
}
