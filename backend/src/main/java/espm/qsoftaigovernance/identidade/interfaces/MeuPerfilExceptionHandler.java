package espm.qsoftaigovernance.identidade.interfaces;

import espm.qsoftaigovernance.identidade.application.DadosUsuarioInvalidosException;
import espm.qsoftaigovernance.identidade.application.SenhaAtualIncorretaException;
import espm.qsoftaigovernance.identidade.application.UsuarioNaoEncontradoException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

@RestControllerAdvice(assignableTypes = MeuPerfilController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class MeuPerfilExceptionHandler {

    @ExceptionHandler(DadosUsuarioInvalidosException.class)
    public ProblemDetail dadosInvalidos(DadosUsuarioInvalidosException exception) {
        return problema(HttpStatus.BAD_REQUEST, "PERFIL_INVALIDO", exception.getMessage());
    }

    @ExceptionHandler(SenhaAtualIncorretaException.class)
    public ProblemDetail senhaIncorreta(SenhaAtualIncorretaException exception) {
        return problema(HttpStatus.BAD_REQUEST, "SENHA_ATUAL_INCORRETA", "A senha atual informada está incorreta.");
    }

    @ExceptionHandler(UsuarioNaoEncontradoException.class)
    public ProblemDetail naoEncontrado(UsuarioNaoEncontradoException exception) {
        return problema(HttpStatus.NOT_FOUND, "PERFIL_NAO_ENCONTRADO", "Perfil não encontrado.");
    }

    private static ProblemDetail problema(HttpStatus status, String codigo, String detalhe) {
        var problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setType(URI.create("about:blank"));
        problema.setProperty("codigo", codigo);
        return problema;
    }
}
