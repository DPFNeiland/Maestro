package espm.qsoftaigovernance.identidade.application;

public class GerenteConflitoException extends RuntimeException {
    public GerenteConflitoException(String message) {
        super(message);
    }

    public GerenteConflitoException(Throwable cause) {
        super("O funcionário já possui um vínculo gerencial incompatível", cause);
    }
}
