package espm.qsoftaigovernance.governanca.interfaces;

import espm.qsoftaigovernance.governanca.application.ConsultaConsumoIaInvalidaException;
import espm.qsoftaigovernance.identidade.application.AcessoEmpresaNegadoException;
import espm.qsoftaigovernance.identidade.application.RecursoForaDoEscopoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static espm.qsoftaigovernance.governanca.interfaces.HttpExceptionHandler.problema;

@RestControllerAdvice(assignableTypes = ConsumoEquipeController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ConsumoEquipeExceptionHandler {

    @ExceptionHandler(AcessoEmpresaNegadoException.class)
    ProblemDetail acessoNegado(AcessoEmpresaNegadoException exception) {
        return problema(HttpStatus.FORBIDDEN, "ACESSO_EMPRESA_NEGADO",
                "A empresa solicitada não pertence ao escopo autenticado.");
    }

    @ExceptionHandler(RecursoForaDoEscopoException.class)
    ProblemDetail naoEncontrado(RecursoForaDoEscopoException exception) {
        return problema(HttpStatus.NOT_FOUND, "RECURSO_NAO_ENCONTRADO",
                "Recurso não encontrado no escopo autorizado.");
    }

    @ExceptionHandler(ConsultaConsumoIaInvalidaException.class)
    ProblemDetail consultaInvalida(ConsultaConsumoIaInvalidaException exception) {
        return problema(HttpStatus.BAD_REQUEST, "CONSULTA_INVALIDA",
                "Verifique o período, a paginação e os identificadores informados.");
    }
}
