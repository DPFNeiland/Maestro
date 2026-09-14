package org.espm.validarlgpd.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "lgpd_risk_decisions")
public class RiskDecision {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String tenantId;

    @Column(nullable = false, length = 150)
    private String tableName;

    @Column(nullable = false, length = 150)
    private String fieldName;

    @Column(nullable = false, length = 150)
    private String responsibleUser;

    @Column(nullable = false, length = 1000)
    private String justification;

    @Column(length = 100)
    private String jiraReference;

    @Column(length = 100)
    private String adrReference;

    @Column(nullable = false)
    private Instant decidedAt;

    protected RiskDecision() {}

    public RiskDecision(String tenantId, String tableName, String fieldName, String responsibleUser,
                        String justification, String jiraReference, String adrReference, Instant decidedAt) {
        this.tenantId = tenantId;
        this.tableName = tableName;
        this.fieldName = fieldName;
        this.responsibleUser = responsibleUser;
        this.justification = justification;
        this.jiraReference = jiraReference;
        this.adrReference = adrReference;
        this.decidedAt = decidedAt;
    }

    public Long getId() { return id; }
    public String getTenantId() { return tenantId; }
    public String getTableName() { return tableName; }
    public String getFieldName() { return fieldName; }
    public String getResponsibleUser() { return responsibleUser; }
    public String getJustification() { return justification; }
    public String getJiraReference() { return jiraReference; }
    public String getAdrReference() { return adrReference; }
    public Instant getDecidedAt() { return decidedAt; }
}
