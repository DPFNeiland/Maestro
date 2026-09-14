package espm.qsoftaigovernance.organizacao.application;

public class RecursoOrganizacionalNaoEncontradoException extends RuntimeException {

    public RecursoOrganizacionalNaoEncontradoException(String recurso) {
        super(recurso + " não encontrado no escopo informado");
    }
}
