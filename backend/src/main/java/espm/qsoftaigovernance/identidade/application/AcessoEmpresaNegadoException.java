package espm.qsoftaigovernance.identidade.application;

/** Indica tentativa autenticada de acessar uma empresa fora do escopo do usuário. */
public class AcessoEmpresaNegadoException extends RuntimeException {

    public AcessoEmpresaNegadoException() {
        super("A empresa solicitada não pertence ao escopo autenticado");
    }
}
