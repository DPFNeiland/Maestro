package espm.qsoftaigovernance.identidade.application;

public class SenhaAtualIncorretaException extends RuntimeException {

    public SenhaAtualIncorretaException() {
        super("A senha atual informada está incorreta");
    }
}
