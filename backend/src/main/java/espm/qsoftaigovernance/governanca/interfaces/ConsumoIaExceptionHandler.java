package espm.qsoftaigovernance.governanca.interfaces;

import espm.qsoftaigovernance.governanca.application.ConsumoIaDuplicadoException;
import espm.qsoftaigovernance.governanca.application.ConsultaConsumoIaInvalidaException;
import espm.qsoftaigovernance.governanca.application.ConsumoIaNaoEncontradoException;
import espm.qsoftaigovernance.governanca.application.ConsumoIaInvalidoException;
import espm.qsoftaigovernance.governanca.application.ReferenciaConsumoIaInvalidaException;
import espm.qsoftaigovernance.identidade.application.AcessoEmpresaNegadoException;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import static espm.qsoftaigovernance.governanca.interfaces.HttpExceptionHandler.problema;

/** Traduz somente erros esperados do caso de uso de consumo, no seu controller. */
@RestControllerAdvice(assignableTypes = ConsumoIaController.class)
@Profile({"dev", "test"})
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ConsumoIaExceptionHandler {

    @ExceptionHandler(AcessoEmpresaNegadoException.class)
    public ProblemDetail acessoEmpresaNegado(AcessoEmpresaNegadoException exception) {
        return problema(HttpStatus.FORBIDDEN, "ACESSO_NEGADO",
                "A identidade autenticada não possui acesso à empresa solicitada.");
    }

    @ExceptionHandler(ConsultaConsumoIaInvalidaException.class)
    public ProblemDetail consultaInvalida(ConsultaConsumoIaInvalidaException exception) {
        return problema(HttpStatus.BAD_REQUEST, "CONSULTA_INVALIDA",
                "Verifique os identificadores, o período e os limites de paginação do contrato de consumo.");
    }

    @ExceptionHandler(ConsumoIaNaoEncontradoException.class)
    public ProblemDetail consumoNaoEncontrado(ConsumoIaNaoEncontradoException exception) {
        return problema(HttpStatus.NOT_FOUND, "CONSUMO_NAO_ENCONTRADO",
                "Consumo de IA não encontrado no escopo consultado.");
    }

    @ExceptionHandler(ConsumoIaInvalidoException.class)
    public ProblemDetail dadosInvalidos(ConsumoIaInvalidoException exception) {
        return problema(HttpStatus.BAD_REQUEST, "CONSUMO_INVALIDO",
                "Verifique os campos obrigatórios, limites e valores permitidos no contrato de consumo.");
    }

    @ExceptionHandler(ConsumoIaDuplicadoException.class)
    public ProblemDetail consumoDuplicado(ConsumoIaDuplicadoException exception) {
        return problema(HttpStatus.CONFLICT, "CONSUMO_DUPLICADO",
                "Já existe um consumo com esse identificador. O registro existente não foi alterado.");
    }

    @ExceptionHandler(ReferenciaConsumoIaInvalidaException.class)
    public ProblemDetail referenciasInvalidas(ReferenciaConsumoIaInvalidaException exception) {
        return problema(HttpStatus.UNPROCESSABLE_CONTENT, "REFERENCIAS_INVALIDAS",
                "Verifique a existência e o vínculo das referências de empresa, colaborador, departamento, ferramenta, modelo e projeto.");
    }
}
