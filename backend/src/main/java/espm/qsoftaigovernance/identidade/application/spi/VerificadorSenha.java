package espm.qsoftaigovernance.identidade.application.spi;

/** Porta para comparação constante com hashes de senha adaptativos. */
@FunctionalInterface
public interface VerificadorSenha {

    boolean corresponde(String senha, String senhaHashOuNulo);
}
