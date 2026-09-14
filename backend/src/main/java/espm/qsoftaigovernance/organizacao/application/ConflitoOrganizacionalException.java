package espm.qsoftaigovernance.organizacao.application;

public class ConflitoOrganizacionalException extends RuntimeException {

    public ConflitoOrganizacionalException() {
        super("O cadastro conflita com um registro organizacional existente");
    }

    public ConflitoOrganizacionalException(Throwable cause) {
        super("O cadastro conflita com um registro organizacional existente", cause);
    }
}
