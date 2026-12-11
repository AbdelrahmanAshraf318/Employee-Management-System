package com.example.Employee.Management.System.models;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="AUDIT_EVENT", indexes=@Index(name="idx_audit_company_time", columnList="company_id,occurred_at"))
public class AuditEvent {
    @Id @GeneratedValue(strategy=GenerationType.UUID) @Column(name="audit_event_id", columnDefinition="BINARY(16)") private UUID id;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="company_id", nullable=false) private Company company;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="actor_user_id") private User actor;
    @Column(name="action_name", nullable=false, length=80) private String action;
    @Column(name="entity_type", nullable=false, length=80) private String entityType;
    @Column(name="entity_id", columnDefinition="BINARY(16)") private UUID entityId;
    @Column(name="summary", length=500) private String summary;
    @Column(name="occurred_at", nullable=false) private Instant occurredAt=Instant.now();
    protected AuditEvent() { }
    public AuditEvent(Company company, User actor, String action, String entityType, UUID entityId, String summary) {
        this.company=company;this.actor=actor;this.action=action;this.entityType=entityType;this.entityId=entityId;this.summary=summary;
    }
    public UUID getId(){return id;} public Company getCompany(){return company;} public User getActor(){return actor;}
    public String getAction(){return action;} public String getEntityType(){return entityType;} public UUID getEntityId(){return entityId;}
    public String getSummary(){return summary;} public Instant getOccurredAt(){return occurredAt;}
}
