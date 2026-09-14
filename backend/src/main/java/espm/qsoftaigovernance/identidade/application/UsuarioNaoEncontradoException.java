package espm.qsoftaigovernance.identidade.application;

public class UsuarioNaoEncontradoException extends RuntimeException {

    public UsuarioNaoEncontradoException() {
        super("Usuário não encontrado no escopo informado");
    }
}
