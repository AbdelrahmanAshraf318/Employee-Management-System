package com.example.Employee.Management.System.models;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "COMPANY_MEMBERSHIP", uniqueConstraints = @UniqueConstraint(name = "uk_membership_company_user", columnNames = {"company_id", "user_id"}))
public class CompanyMembership {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "membership_id", columnDefinition = "BINARY(16)")
    private UUID id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "membership_role", nullable = false, length = 24)
    private MembershipRole role;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected CompanyMembership() { }
    public CompanyMembership(Company company, User user, MembershipRole role) {
        this.company = company; this.user = user; this.role = role;
    }

    public UUID getId() { return id; }
    public Company getCompany() { return company; }
    public User getUser() { return user; }
    public MembershipRole getRole() { return role; }
    public void setRole(MembershipRole role) { this.role = role; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Instant getCreatedAt() { return createdAt; }
}
