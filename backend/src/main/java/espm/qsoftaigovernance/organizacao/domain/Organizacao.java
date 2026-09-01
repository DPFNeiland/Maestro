package espm.qsoftaigovernance.organizacao.domain;

/** Raiz mínima do domínio de Organização. */
public final class Organizacao {

    private final OrganizacaoId id;
    private final String nome;

    public Organizacao(OrganizacaoId id, String nome) {
        if (id == null) {
            throw new IllegalArgumentException("O identificador da organização é obrigatório");
        }
        this.id = id;
        this.nome = normalizarNome(nome);
    }

    public OrganizacaoId id() {
        return id;
    }

    public String nome() {
        return nome;
    }

    private static String normalizarNome(String nome) {
        if (nome == null) {
            throw new IllegalArgumentException("O nome da organização é obrigatório");
        }
        var nomeNormalizado = nome.trim();
        if (nomeNormalizado.isEmpty()) {
            throw new IllegalArgumentException("O nome da organização não pode ser vazio");
        }
        return nomeNormalizado;
    }
}
