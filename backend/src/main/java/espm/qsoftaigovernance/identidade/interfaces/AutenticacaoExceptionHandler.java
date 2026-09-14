package espm.qsoftaigovernance.identidade.interfaces;

import espm.qsoftaigovernance.identidade.application.AutenticacaoInvalidaException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

/** Resposta uniforme sem expor qual parte da autenticação falhou. */
@RestControllerAdvice(assignableTypes = AutenticacaoController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AutenticacaoExceptionHandler {

    @ExceptionHandler(AutenticacaoInvalidaException.class)
    public ResponseEntity<ProblemDetail> autenticacaoInvalida(AutenticacaoInvalidaException exception) {
        var problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                "Credenciais ou token de autenticação inválidos."
        );
        problema.setType(URI.create("about:blank"));
        problema.setProperty("codigo", "AUTENTICACAO_INVALIDA");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .cacheControl(CacheControl.noStore())
                .body(problema);
    }
}
