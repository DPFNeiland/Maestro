package org.espm.validarlgpd.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "lgpd_risk_decisions",
       indexes = {
           @Index(name = "idx_lgpd_risk_lookup", columnList = "tenant_id,table_name,field_name,status"),
           @Index(name = "idx_lgpd_risk_inventory", columnList = "inventory_version,migration_reference")
       })
public class RiskDecision {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, length = 100)
    private String tenantId;

    @Column(name = "table_name", nullable = false, length = 150)
    private String tableName;

    @Column(name = "field_name", nullable = false, length = 150)
    private String fieldName;

    @Column(name = "inventory_version", nullable = false, length = 50)
    private String inventoryVersion;

    @Column(name = "migration_reference", nullable = false, length = 100)
    private String migrationReference;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DecisionStatus status;

    @Column(name = "responsible_user", nullable = false, length = 150)
    private String responsibleUser;

    @Column(nullable = false, length = 1000)
    private String justification;

    @Column(length = 100)
    private String jiraReference;

    @Column(length = 100)
    private String adrReference;

    @Column(nullable = false)
    private Instant decidedAt;

    @Column(length = 150)
    private String revokedBy;

    private Instant revokedAt;

    protected RiskDecision() {}

    private RiskDecision(String tenantId, String tableName, String fieldName, String inventoryVersion,
                         String migrationReference, DecisionStatus status, String responsibleUser,
                         String justification, String jiraReference, String adrReference, Instant decidedAt) {
        this.tenantId = tenantId;
        this.tableName = tableName;
        this.fieldName = fieldName;
        this.inventoryVersion = inventoryVersion;
        this.migrationReference = migrationReference;
        this.status = status;
        this.responsibleUser = responsibleUser;
        this.justification = justification;
        this.jiraReference = jiraReference;
        this.adrReference = adrReference;
        this.decidedAt = decidedAt;
    }

    public static RiskDecision active(String tenantId, String tableName, String fieldName, String inventoryVersion,
                                      String migrationReference, String responsibleUser, String justification,
                                      String jiraReference, String adrReference, Instant decidedAt) {
        return new RiskDecision(tenantId, tableName, fieldName, inventoryVersion, migrationReference,
                DecisionStatus.ACTIVE, responsibleUser, justification, jiraReference, adrReference, decidedAt);
    }

    public void revoke(String userId, Instant when) {
        this.status = DecisionStatus.REVOKED;
        this.revokedBy = userId;
        this.revokedAt = when;
    }

    public Long getId() { return id; }
    public String getTenantId() { return tenantId; }
    public String getTableName() { return tableName; }
    public String getFieldName() { return fieldName; }
    public String getInventoryVersion() { return inventoryVersion; }
    public String getMigrationReference() { return migrationReference; }
    public DecisionStatus getStatus() { return status; }
    public String getResponsibleUser() { return responsibleUser; }
    public String getJustification() { return justification; }
    public String getJiraReference() { return jiraReference; }
    public String getAdrReference() { return adrReference; }
    public Instant getDecidedAt() { return decidedAt; }
    public String getRevokedBy() { return revokedBy; }
    public Instant getRevokedAt() { return revokedAt; }
}
