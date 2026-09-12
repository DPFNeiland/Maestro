package espm.qsoftaigovernance.identidade.infrastructure.persistence;

import espm.qsoftaigovernance.identidade.application.spi.AutenticacaoRepository;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/** Registro de auditoria de tentativas de login, sem armazenar senhas ou tokens. */
@Entity
@Table(name = "authentication_login_events")
public class EventoLoginJpaEntity {

    @Id
    @Column(name = "login_event_id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "user_id", updatable = false, length = 64)
    private String usuarioId;

    @Column(name = "email_normalized", nullable = false, updatable = false, length = 320)
    private String emailNormalizado;

    @Enumerated(EnumType.STRING)
    @Column(name = "result", nullable = false, updatable = false, length = 16)
    private AutenticacaoRepository.ResultadoLogin resultado;

    @Column(name = "occurred_at", nullable = false, updatable = false)
    private Instant ocorridoEm;

    protected EventoLoginJpaEntity() {
    }

    public EventoLoginJpaEntity(
            UUID id,
            String usuarioId,
            String emailNormalizado,
            AutenticacaoRepository.ResultadoLogin resultado,
            Instant ocorridoEm
    ) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.emailNormalizado = emailNormalizado;
        this.resultado = resultado;
        this.ocorridoEm = ocorridoEm;
    }
}
