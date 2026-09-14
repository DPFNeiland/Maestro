package espm.qsoftaigovernance.identidade.application;

public class UsuarioDuplicadoException extends RuntimeException {

    public UsuarioDuplicadoException(Throwable cause) {
        super("Já existe um usuário com o identificador ou e-mail informado", cause);
    }

    public UsuarioDuplicadoException() {
        super("Já existe um usuário com o identificador ou e-mail informado");
    }
}
