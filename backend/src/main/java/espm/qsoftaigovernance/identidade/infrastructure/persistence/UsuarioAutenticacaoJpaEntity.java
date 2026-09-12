package espm.qsoftaigovernance.identidade.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "auth_users")
public class UsuarioAutenticacaoJpaEntity {

    @Id
    @Column(name = "user_id", nullable = false, updatable = false, length = 64)
    private String id;

    @Column(name = "company_id", nullable = false, updatable = false, length = 64)
    private String empresaId;

    @Column(name = "email_normalized", nullable = false, unique = true, length = 320)
    private String emailNormalizado;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String senhaHash;

    @Column(name = "active", nullable = false)
    private boolean ativo;

    protected UsuarioAutenticacaoJpaEntity() {
    }

    public String getId() {
        return id;
    }

    public String getEmpresaId() {
        return empresaId;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public boolean isAtivo() {
        return ativo;
    }
}
