package espm.qsoftaigovernance.gatewayia.infrastructure.persistence;

import espm.qsoftaigovernance.gatewayia.domain.MetadadoUsoIa.CategoriaRisco;
import espm.qsoftaigovernance.gatewayia.domain.MetadadoUsoIa.Status;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Entidade restrita aos campos permitidos de governança e observabilidade. */
@Entity
@Table(name = "ai_gateway_usage_metadata")
public class MetadadoUsoIaJpaEntity {

    @Id
    @Column(name = "usage_metadata_id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "occurred_at", nullable = false, updatable = false)
    private Instant ocorridoEm;

    @Column(name = "company_id", nullable = false, updatable = false, length = 64)
    private String tenantId;

    @Column(name = "user_id", nullable = false, updatable = false, length = 64)
    private String usuarioId;

    @Column(name = "provider", nullable = false, updatable = false, length = 100)
    private String provedor;

    @Column(name = "model", nullable = false, updatable = false, length = 150)
    private String modelo;

    @Column(name = "input_tokens", updatable = false)
    private Long tokensEntrada;

    @Column(name = "output_tokens", updatable = false)
    private Long tokensSaida;

    @Column(name = "cost_usd", updatable = false, precision = 19, scale = 8)
    private BigDecimal custoUsd;

    @Column(name = "latency_ms", updatable = false, precision = 19, scale = 3)
    private BigDecimal latenciaMs;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, updatable = false, length = 16)
    private Status status;

    @Column(name = "error_type", updatable = false, length = 64)
    private String tipoErro;

    @Column(name = "error_code", updatable = false, length = 100)
    private String codigoErro;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_category", updatable = false, length = 16)
    private CategoriaRisco categoriaRisco;

    @Column(name = "external_request_id", updatable = false, length = 512)
    private String requisicaoExternaId;

    protected MetadadoUsoIaJpaEntity() {
    }

    public MetadadoUsoIaJpaEntity(
            UUID id,
            Instant ocorridoEm,
            String tenantId,
            String usuarioId,
            String provedor,
            String modelo,
            Long tokensEntrada,
            Long tokensSaida,
            BigDecimal custoUsd,
            BigDecimal latenciaMs,
            Status status,
            String tipoErro,
            String codigoErro,
            CategoriaRisco categoriaRisco,
            String requisicaoExternaId
    ) {
        this.id = id;
        this.ocorridoEm = ocorridoEm;
        this.tenantId = tenantId;
        this.usuarioId = usuarioId;
        this.provedor = provedor;
        this.modelo = modelo;
        this.tokensEntrada = tokensEntrada;
        this.tokensSaida = tokensSaida;
        this.custoUsd = custoUsd;
        this.latenciaMs = latenciaMs;
        this.status = status;
        this.tipoErro = tipoErro;
        this.codigoErro = codigoErro;
        this.categoriaRisco = categoriaRisco;
        this.requisicaoExternaId = requisicaoExternaId;
    }

    public UUID getId() {
        return id;
    }

    public Instant getOcorridoEm() {
        return ocorridoEm;
    }

    public String getTenantId() {
        return tenantId;
    }

    public String getUsuarioId() {
        return usuarioId;
    }

    public String getProvedor() {
        return provedor;
    }

    public String getModelo() {
        return modelo;
    }

    public Long getTokensEntrada() {
        return tokensEntrada;
    }

    public Long getTokensSaida() {
        return tokensSaida;
    }

    public BigDecimal getCustoUsd() {
        return custoUsd;
    }

    public BigDecimal getLatenciaMs() {
        return latenciaMs;
    }

    public Status getStatus() {
        return status;
    }

    public String getTipoErro() {
        return tipoErro;
    }

    public String getCodigoErro() {
        return codigoErro;
    }

    public CategoriaRisco getCategoriaRisco() {
        return categoriaRisco;
    }

    public String getRequisicaoExternaId() {
        return requisicaoExternaId;
    }
}
