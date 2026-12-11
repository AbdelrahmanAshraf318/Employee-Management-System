package com.example.Employee.Management.System.service;

import com.example.Employee.Management.System.dtos.*;
import com.example.Employee.Management.System.models.*;
import com.example.Employee.Management.System.repository.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class LeaveService {
    private final LeaveRequestRepo requests;
    private final EmployeeRepo employees;
    private final CompanyRepo companies;
    private final TenantAccessService access;
    private final AuditService audit;
    public LeaveService(LeaveRequestRepo requests, EmployeeRepo employees, CompanyRepo companies, TenantAccessService access, AuditService audit) {
        this.requests=requests; this.employees=employees; this.companies=companies; this.access=access; this.audit=audit;
    }

    @Transactional
    public LeaveResponse submit(UUID companyId, LeaveCreateRequest request) {
        CompanyMembership membership = access.requireMembership(companyId);
        Employee employee = employees.findById(membership.getUser().getId()).filter(Employee::isEnabled)
                .orElseThrow(() -> new AccessDeniedException("Only active employees can request leave"));
        if (request.endDate().isBefore(request.startDate())) throw new IllegalArgumentException("End date must be on or after start date");
        if (request.startDate().isBefore(java.time.LocalDate.now())) throw new IllegalArgumentException("Leave must start today or later");
        if (requests.hasOverlappingRequest(employee.getId(), List.of(LeaveStatus.PENDING, LeaveStatus.APPROVED), request.startDate(), request.endDate()))
            throw new IllegalArgumentException("This leave request overlaps another pending or approved request");
        Company company = companies.findById(companyId).orElseThrow(() -> new EntityNotFoundException("Company not found"));
        LeaveRequest saved = requests.save(new LeaveRequest(company, employee, request.leaveType().trim(), request.startDate(), request.endDate(), request.reason().trim()));
        audit.record(companyId,"leave.submitted","LeaveRequest",saved.getId(),"Leave request submitted for " + saved.getStartDate() + " to " + saved.getEndDate());
        return toResponse(saved);
    }

    public List<LeaveResponse> mine(UUID companyId) {
        CompanyMembership membership = access.requireMembership(companyId);
        return requests.findByEmployeeIdOrderBySubmittedAtDesc(membership.getUser().getId()).stream().map(this::toResponse).toList();
    }

    public List<LeaveResponse> team(UUID companyId, LeaveStatus status) {
        access.requireMembership(companyId, MembershipRole.OWNER, MembershipRole.HR_ADMIN, MembershipRole.MANAGER);
        List<LeaveRequest> list = status == null ? requests.findByCompanyIdOrderBySubmittedAtDesc(companyId) : requests.findByCompanyIdAndStatusOrderBySubmittedAtAsc(companyId, status);
        return list.stream().map(this::toResponse).toList();
    }

    @Transactional
    public LeaveResponse review(UUID companyId, UUID requestId, LeaveReviewRequest review) {
        access.requireMembership(companyId, MembershipRole.OWNER, MembershipRole.HR_ADMIN, MembershipRole.MANAGER);
        if (review.status() != LeaveStatus.APPROVED && review.status() != LeaveStatus.REJECTED)
            throw new IllegalArgumentException("A review must approve or reject the request");
        LeaveRequest request = requests.findByIdAndCompanyId(requestId, companyId).orElseThrow(() -> new EntityNotFoundException("Leave request not found"));
        if (request.getStatus() != LeaveStatus.PENDING) throw new IllegalArgumentException("Only pending requests can be reviewed");
        User reviewer = access.currentUser();
        if (reviewer.getId().equals(request.getEmployee().getId())) throw new AccessDeniedException("You cannot review your own request");
        request.review(review.status(), reviewer, review.reviewNote());
        LeaveRequest saved=requests.save(request);
        audit.record(companyId,"leave." + review.status().name().toLowerCase(),"LeaveRequest",saved.getId(),"Leave request reviewed");
        return toResponse(saved);
    }

    private LeaveResponse toResponse(LeaveRequest r) {
        return new LeaveResponse(r.getId(), r.getEmployee().getId(), r.getEmployee().getName(), r.getLeaveType(), r.getStartDate(),
                r.getEndDate(), ChronoUnit.DAYS.between(r.getStartDate(), r.getEndDate()) + 1, r.getReason(), r.getStatus(),
                r.getSubmittedAt(), r.getReviewedBy() == null ? null : r.getReviewedBy().getName(), r.getReviewedAt(), r.getReviewNote());
    }
}
