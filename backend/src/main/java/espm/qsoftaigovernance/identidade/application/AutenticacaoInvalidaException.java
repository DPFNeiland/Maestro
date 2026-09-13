package espm.qsoftaigovernance.identidade.application;

/** Evita revelar se a falha ocorreu no usuário, na senha ou no token. */
public class AutenticacaoInvalidaException extends RuntimeException {

    public AutenticacaoInvalidaException() {
        super("Credenciais ou token inválidos");
    }
}
