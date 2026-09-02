package espm.qsoftaigovernance.governanca.interfaces;

import espm.qsoftaigovernance.governanca.application.ConsumoIaDuplicadoException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;

/** Erros HTTP seguros, sem SQL, valores rejeitados ou detalhes de infraestrutura. */
@RestControllerAdvice
public class ConsumoIaExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail dadosInvalidos(IllegalArgumentException exception) {
        return problema(HttpStatus.BAD_REQUEST, "CONSUMO_INVALIDO",
                "Verifique os campos obrigatórios, limites e valores permitidos no contrato de consumo.");
    }

    @ExceptionHandler(ConsumoIaDuplicadoException.class)
    public ProblemDetail consumoDuplicado(ConsumoIaDuplicadoException exception) {
        return problema(HttpStatus.CONFLICT, "CONSUMO_DUPLICADO",
                "Já existe um consumo com esse identificador. O registro existente não foi alterado.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail referenciasInvalidas(DataIntegrityViolationException exception) {
        return problema(HttpStatus.UNPROCESSABLE_CONTENT, "REFERENCIAS_INVALIDAS",
                "Verifique a existência e o vínculo das referências de empresa, colaborador, departamento, ferramenta, modelo e projeto.");
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception exception, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request
    ) {
        var erro = problema(status, "REQUISICAO_INVALIDA",
                "Verifique o formato JSON, os campos obrigatórios, o método e o tipo de conteúdo da requisição.");
        return super.handleExceptionInternal(exception, erro, headers, status, request);
    }

    private static ProblemDetail problema(HttpStatusCode status, String codigo, String detalhe) {
        var problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setType(URI.create("about:blank"));
        problema.setProperty("codigo", codigo);
        return problema;
    }
}
