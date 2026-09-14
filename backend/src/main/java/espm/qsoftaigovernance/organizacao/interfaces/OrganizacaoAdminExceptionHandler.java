package espm.qsoftaigovernance.organizacao.interfaces;

import espm.qsoftaigovernance.organizacao.application.ConflitoOrganizacionalException;
import espm.qsoftaigovernance.organizacao.application.DadosOrganizacionaisInvalidosException;
import espm.qsoftaigovernance.organizacao.application.RecursoOrganizacionalNaoEncontradoException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

@RestControllerAdvice(assignableTypes = OrganizacaoAdminController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class OrganizacaoAdminExceptionHandler {

    @ExceptionHandler(DadosOrganizacionaisInvalidosException.class)
    public ProblemDetail dadosInvalidos(DadosOrganizacionaisInvalidosException exception) {
        return problema(HttpStatus.BAD_REQUEST, "DADOS_ORGANIZACIONAIS_INVALIDOS",
                "Verifique os campos obrigatórios e os limites do cadastro organizacional.");
    }

    @ExceptionHandler(RecursoOrganizacionalNaoEncontradoException.class)
    public ProblemDetail naoEncontrado(RecursoOrganizacionalNaoEncontradoException exception) {
        return problema(HttpStatus.NOT_FOUND, "RECURSO_ORGANIZACIONAL_NAO_ENCONTRADO",
                "O recurso não existe no escopo organizacional informado.");
    }

    @ExceptionHandler(ConflitoOrganizacionalException.class)
    public ProblemDetail conflito(ConflitoOrganizacionalException exception) {
        return problema(HttpStatus.CONFLICT, "CONFLITO_ORGANIZACIONAL",
                "O cadastro conflita com um registro organizacional existente.");
    }

    private static ProblemDetail problema(HttpStatus status, String codigo, String detalhe) {
        var problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setType(URI.create("about:blank"));
        problema.setProperty("codigo", codigo);
        return problema;
    }
}
