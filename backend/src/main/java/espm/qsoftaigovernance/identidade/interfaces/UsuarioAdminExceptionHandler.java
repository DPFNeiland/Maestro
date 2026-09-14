package espm.qsoftaigovernance.identidade.interfaces;

import espm.qsoftaigovernance.identidade.application.DadosUsuarioInvalidosException;
import espm.qsoftaigovernance.identidade.application.UsuarioDuplicadoException;
import espm.qsoftaigovernance.identidade.application.UsuarioNaoEncontradoException;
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

@RestControllerAdvice(assignableTypes = UsuarioAdminController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class UsuarioAdminExceptionHandler {

    @ExceptionHandler({DadosUsuarioInvalidosException.class, DadosOrganizacionaisInvalidosException.class})
    public ProblemDetail dadosInvalidos(RuntimeException exception) {
        return problema(HttpStatus.BAD_REQUEST, "USUARIO_INVALIDO",
                "Verifique os dados obrigatórios e os limites do cadastro de usuário.");
    }

    @ExceptionHandler({UsuarioNaoEncontradoException.class, RecursoOrganizacionalNaoEncontradoException.class})
    public ProblemDetail naoEncontrado(RuntimeException exception) {
        return problema(HttpStatus.NOT_FOUND, "REFERENCIA_NAO_ENCONTRADA",
                "Usuário ou referência organizacional não encontrado no escopo informado.");
    }

    @ExceptionHandler({UsuarioDuplicadoException.class, ConflitoOrganizacionalException.class})
    public ProblemDetail conflito(RuntimeException exception) {
        return problema(HttpStatus.CONFLICT, "USUARIO_DUPLICADO",
                "Já existe um usuário com o identificador ou e-mail informado.");
    }

    private static ProblemDetail problema(HttpStatus status, String codigo, String detalhe) {
        var problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setType(URI.create("about:blank"));
        problema.setProperty("codigo", codigo);
        return problema;
    }
}
