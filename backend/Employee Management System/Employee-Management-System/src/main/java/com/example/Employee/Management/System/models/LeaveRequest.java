package com.example.Employee.Management.System.models;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "LEAVE_REQUEST", indexes = {
        @Index(name = "idx_leave_company_status", columnList = "company_id,status"),
        @Index(name = "idx_leave_employee_dates", columnList = "employee_id,start_date,end_date")
})
public class LeaveRequest {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "leave_request_id", columnDefinition = "BINARY(16)")
    private UUID id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;
    @Column(name = "leave_type", nullable = false, length = 60) private String leaveType;
    @Column(name = "start_date", nullable = false) private LocalDate startDate;
    @Column(name = "end_date", nullable = false) private LocalDate endDate;
    @Column(name = "reason", nullable = false, length = 1000) private String reason;
    @Enumerated(EnumType.STRING) @Column(name = "status", nullable = false, length = 16) private LeaveStatus status = LeaveStatus.PENDING;
    @Column(name = "submitted_at", nullable = false) private Instant submittedAt = Instant.now();
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "reviewed_by_user_id") private User reviewedBy;
    @Column(name = "reviewed_at") private Instant reviewedAt;
    @Column(name = "review_note", length = 1000) private String reviewNote;

    protected LeaveRequest() { }
    public LeaveRequest(Company company, Employee employee, String leaveType, LocalDate startDate, LocalDate endDate, String reason) {
        this.company = company; this.employee = employee; this.leaveType = leaveType; this.startDate = startDate; this.endDate = endDate; this.reason = reason;
    }
    public UUID getId() { return id; }
    public Company getCompany() { return company; }
    public Employee getEmployee() { return employee; }
    public String getLeaveType() { return leaveType; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getReason() { return reason; }
    public LeaveStatus getStatus() { return status; }
    public Instant getSubmittedAt() { return submittedAt; }
    public User getReviewedBy() { return reviewedBy; }
    public Instant getReviewedAt() { return reviewedAt; }
    public String getReviewNote() { return reviewNote; }
    public void review(LeaveStatus status, User reviewer, String note) { this.status=status; this.reviewedBy=reviewer; this.reviewedAt=Instant.now(); this.reviewNote=note; }
}
