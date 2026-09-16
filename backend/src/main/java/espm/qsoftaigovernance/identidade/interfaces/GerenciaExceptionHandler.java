package espm.qsoftaigovernance.identidade.interfaces;

import espm.qsoftaigovernance.identidade.application.AcessoEmpresaNegadoException;
import espm.qsoftaigovernance.identidade.application.GerenteConflitoException;
import espm.qsoftaigovernance.identidade.application.GerenteInvalidoException;
import espm.qsoftaigovernance.identidade.application.RecursoForaDoEscopoException;
import espm.qsoftaigovernance.identidade.application.UsuarioNaoEncontradoException;
import espm.qsoftaigovernance.organizacao.application.DadosOrganizacionaisInvalidosException;
import espm.qsoftaigovernance.organizacao.application.RecursoOrganizacionalNaoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

@RestControllerAdvice(assignableTypes = {GerenteAdminController.class, EquipeGerencialController.class})
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GerenciaExceptionHandler {

    @ExceptionHandler({GerenteInvalidoException.class, DadosOrganizacionaisInvalidosException.class})
    ProblemDetail invalido(RuntimeException exception) {
        return problema(HttpStatus.BAD_REQUEST, "GERENCIA_INVALIDA", exception.getMessage());
    }

    @ExceptionHandler(GerenteConflitoException.class)
    ProblemDetail conflito(GerenteConflitoException exception) {
        return problema(HttpStatus.CONFLICT, "GERENTE_CONFLITO", exception.getMessage());
    }

    @ExceptionHandler({UsuarioNaoEncontradoException.class, RecursoOrganizacionalNaoEncontradoException.class,
            RecursoForaDoEscopoException.class})
    ProblemDetail naoEncontrado(RuntimeException exception) {
        return problema(HttpStatus.NOT_FOUND, "RECURSO_NAO_ENCONTRADO",
                "Recurso não encontrado no escopo autorizado.");
    }

    @ExceptionHandler(AcessoEmpresaNegadoException.class)
    ProblemDetail acessoNegado(AcessoEmpresaNegadoException exception) {
        return problema(HttpStatus.FORBIDDEN, "ACESSO_EMPRESA_NEGADO",
                "A empresa solicitada não pertence ao escopo autenticado.");
    }

    private static ProblemDetail problema(HttpStatus status, String codigo, String detalhe) {
        var problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setType(URI.create("about:blank"));
        problema.setProperty("codigo", codigo);
        return problema;
    }
}
