package espm.qsoftaigovernance.identidade.infrastructure.persistence;

import espm.qsoftaigovernance.identidade.application.PapelAcesso;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "auth_users")
public class UsuarioAutenticacaoJpaEntity {

    @Id
    @Column(name = "user_id", nullable = false, updatable = false, length = 64)
    private String id;

    @Column(name = "company_id", updatable = false, length = 64)
    private String empresaId;

    @Column(name = "email_normalized", nullable = false, unique = true, length = 320)
    private String emailNormalizado;

    @Column(name = "full_name", nullable = false, length = 200)
    private String nomeCompleto;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String senhaHash;

    @Column(name = "active", nullable = false)
    private boolean ativo;

    @Enumerated(EnumType.STRING)
    @Column(name = "access_role", nullable = false, length = 32)
    private PapelAcesso papel;

    @Column(name = "failed_login_attempts", nullable = false)
    private int tentativasFalhas;

    @Column(name = "failure_window_started_at")
    private Instant janelaFalhasIniciadaEm;

    @Column(name = "locked_until")
    private Instant bloqueadoAte;

    protected UsuarioAutenticacaoJpaEntity() {
    }

    public UsuarioAutenticacaoJpaEntity(
            String id,
            String empresaId,
            String nomeCompleto,
            String emailNormalizado,
            String senhaHash,
            boolean ativo,
            PapelAcesso papel
    ) {
        this.id = id;
        this.empresaId = empresaId;
        this.nomeCompleto = nomeCompleto;
        this.emailNormalizado = emailNormalizado;
        this.senhaHash = senhaHash;
        this.ativo = ativo;
        this.papel = papel;
    }

    public String getId() {
        return id;
    }

    public String getEmpresaId() {
        return empresaId;
    }

    public String getEmailNormalizado() {
        return emailNormalizado;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public PapelAcesso getPapel() {
        return papel;
    }

    public int getTentativasFalhas() {
        return tentativasFalhas;
    }

    public Instant getJanelaFalhasIniciadaEm() {
        return janelaFalhasIniciadaEm;
    }

    public Instant getBloqueadoAte() {
        return bloqueadoAte;
    }

    public void atualizarProtecaoLogin(int tentativas, Instant inicioJanela, Instant bloqueio) {
        this.tentativasFalhas = tentativas;
        this.janelaFalhasIniciadaEm = inicioJanela;
        this.bloqueadoAte = bloqueio;
    }

    public void limparProtecaoLogin() {
        atualizarProtecaoLogin(0, null, null);
    }

    public void atualizarCadastro(
            String nomeCompleto, String emailNormalizado, String senhaHash, boolean ativo, PapelAcesso papel
    ) {
        this.nomeCompleto = nomeCompleto;
        this.emailNormalizado = emailNormalizado;
        if (senhaHash != null) {
            this.senhaHash = senhaHash;
        }
        this.ativo = ativo;
        this.papel = papel;
    }

    public void atualizarPapel(PapelAcesso papel) {
        this.papel = papel;
    }
}
