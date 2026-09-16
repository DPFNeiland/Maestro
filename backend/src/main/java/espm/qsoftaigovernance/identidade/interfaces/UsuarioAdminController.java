package espm.qsoftaigovernance.identidade.interfaces;

import espm.qsoftaigovernance.identidade.application.AdministrarUsuarioUseCase;
import espm.qsoftaigovernance.identidade.application.AdministrarUsuarioUseCase.UsuarioDetalhe;
import espm.qsoftaigovernance.identidade.application.PapelAcesso;
import espm.qsoftaigovernance.identidade.application.UsuarioNaoEncontradoException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/empresas/{empresaId}/usuarios")
public class UsuarioAdminController {

    private final AdministrarUsuarioUseCase usuarios;

    public UsuarioAdminController(AdministrarUsuarioUseCase usuarios) {
        this.usuarios = usuarios;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UsuarioDetalhe> cadastrar(
            @PathVariable String empresaId,
            @Valid @RequestBody CadastrarUsuarioRequest request
    ) {
        var usuario = usuarios.cadastrar(request.paraComando(empresaId));
        return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore()).body(usuario);
    }

    @GetMapping(value = "/{usuarioId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UsuarioDetalhe> consultar(
            @PathVariable String empresaId,
            @PathVariable String usuarioId
    ) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(usuarios.consultar(empresaId, usuarioId).orElseThrow(UsuarioNaoEncontradoException::new));
    }

    @PutMapping(value = "/{usuarioId}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UsuarioDetalhe> atualizar(
            @PathVariable String empresaId,
            @PathVariable String usuarioId,
            @Valid @RequestBody AtualizarUsuarioRequest request
    ) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(usuarios.atualizar(empresaId, usuarioId, request.paraComando()));
    }

    public record CadastrarUsuarioRequest(
            @NotBlank @Size(max = 64) String id,
            @NotBlank @Size(max = 64) String departamentoId,
            @NotBlank @Size(max = 64) String cargoId,
            @NotBlank @Size(max = 50) String senioridade,
            @NotNull LocalDate dataContratacao,
            @Size(max = 100) String centroCusto,
            @Size(max = 200) String nomeCompleto,
            @NotBlank @Email @Size(max = 320) String email,
            @NotBlank String senha,
            @NotNull PapelAcesso perfil,
            boolean ativo
    ) {
        AdministrarUsuarioUseCase.CadastrarUsuario paraComando(String empresaId) {
            return new AdministrarUsuarioUseCase.CadastrarUsuario(
                    id, empresaId, departamentoId, cargoId, senioridade, dataContratacao,
                    centroCusto, nomeCompleto, email, senha, perfil, ativo
            );
        }
    }

    public record AtualizarUsuarioRequest(
            @NotBlank @Size(max = 64) String departamentoId,
            @NotBlank @Size(max = 64) String cargoId,
            @NotBlank @Size(max = 50) String senioridade,
            @NotNull LocalDate dataContratacao,
            @Size(max = 100) String centroCusto,
            @Size(max = 200) String nomeCompleto,
            @NotBlank @Email @Size(max = 320) String email,
            String senha,
            @NotNull PapelAcesso perfil,
            boolean ativo
    ) {
        AdministrarUsuarioUseCase.AtualizarUsuario paraComando() {
            return new AdministrarUsuarioUseCase.AtualizarUsuario(
                    departamentoId, cargoId, senioridade, dataContratacao,
                    centroCusto, nomeCompleto, email, senha, perfil, ativo
            );
        }
    }
}
