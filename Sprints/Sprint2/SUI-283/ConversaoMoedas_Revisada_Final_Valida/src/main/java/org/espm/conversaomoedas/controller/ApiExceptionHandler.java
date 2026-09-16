package org.espm.conversaomoedas.controller;

import java.util.stream.Collectors;

import org.espm.conversaomoedas.service.ExchangeRateProviderException;
import org.espm.conversaomoedas.service.InvalidConversionRequestException;
import org.espm.conversaomoedas.service.UnsupportedConversionResultException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.Nullable;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoResourceFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.context.request.WebRequest;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(ExchangeRateProviderException.class)
    public ProblemDetail handleProviderFailure() {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.SERVICE_UNAVAILABLE);
        problem.setTitle("Serviço de câmbio indisponível");
        problem.setDetail("Não foi possível consultar a taxa de câmbio.");
        return problem;
    }

    @ExceptionHandler(InvalidConversionRequestException.class)
    public ProblemDetail handleInvalidConversionRequest(InvalidConversionRequestException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Requisição inválida");
        problem.setDetail(ex.getMessage());
        return problem;
    }

    @ExceptionHandler(UnsupportedConversionResultException.class)
    public ProblemDetail handleUnsupportedConversionResult(UnsupportedConversionResultException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_ENTITY);
        problem.setTitle("Resultado não suportado");
        problem.setDetail(ex.getMessage());
        return problem;
    }

    @Override
    protected org.springframework.http.ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Dados inválidos");
        problem.setDetail(ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; ")));
        return ResponseEntitySupport.body(problem);
    }

    @Override
    protected org.springframework.http.ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("JSON inválido");
        problem.setDetail("O corpo da requisição não pôde ser interpretado.");
        return ResponseEntitySupport.body(problem);
    }

    @Override
    protected org.springframework.http.ResponseEntity<Object> handleHttpMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
        problem.setTitle("Tipo de conteúdo não suportado");
        problem.setDetail("O tipo de conteúdo enviado não é suportado.");
        return ResponseEntitySupport.body(problem);
    }

    @Override
    protected org.springframework.http.ResponseEntity<Object> handleHttpMediaTypeNotAcceptable(
            HttpMediaTypeNotAcceptableException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.NOT_ACCEPTABLE);
        problem.setTitle("Formato de resposta não suportado");
        problem.setDetail("Não foi possível gerar a resposta em um formato aceito pelo cliente.");
        return ResponseEntitySupport.body(problem);
    }

    @Override
    protected org.springframework.http.ResponseEntity<Object> handleHttpRequestMethodNotSupported(
            HttpRequestMethodNotSupportedException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.METHOD_NOT_ALLOWED);
        problem.setTitle("Método HTTP não suportado");
        problem.setDetail("O método HTTP utilizado não é suportado para este endpoint.");
        return ResponseEntitySupport.body(problem);
    }

    @Override
    protected org.springframework.http.ResponseEntity<Object> handleNoResourceFoundException(
            NoResourceFoundException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        problem.setTitle("Recurso não encontrado");
        problem.setDetail("O recurso solicitado não foi encontrado.");
        return ResponseEntitySupport.body(problem);
    }

    @Override
    protected org.springframework.http.ResponseEntity<Object> handleExceptionInternal(
            Exception ex,
            @Nullable Object body,
            HttpHeaders headers,
            HttpStatusCode statusCode,
            WebRequest request) {
        if (statusCode.is5xxServerError()) {
            LOGGER.error("Falha inesperada ao processar a requisição", ex);
            ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
            problem.setTitle("Erro interno");
            problem.setDetail("Ocorreu um erro inesperado ao processar a requisição.");
            return ResponseEntitySupport.body(problem);
        }
        return super.handleExceptionInternal(ex, body, headers, statusCode, request);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedFailure(Exception ex) {
        LOGGER.error("Falha inesperada ao processar a requisição", ex);
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        problem.setTitle("Erro interno");
        problem.setDetail("Ocorreu um erro inesperado ao processar a requisição.");
        return problem;
    }

    private static final class ResponseEntitySupport {
        private ResponseEntitySupport() {
        }

        private static org.springframework.http.ResponseEntity<Object> body(ProblemDetail problem) {
            return org.springframework.http.ResponseEntity.status(problem.getStatus()).body(problem);
        }
    }
}
