package com.example.Employee.Management.System.service;

import com.example.Employee.Management.System.dtos.CompanyResponse;
import com.example.Employee.Management.System.dtos.MembershipResponse;
import com.example.Employee.Management.System.models.Company;
import com.example.Employee.Management.System.models.CompanyMembership;
import com.example.Employee.Management.System.models.MembershipRole;
import com.example.Employee.Management.System.models.Role;
import com.example.Employee.Management.System.repository.CompanyMembershipRepo;
import com.example.Employee.Management.System.repository.CompanyRepo;
import com.example.Employee.Management.System.repository.DepartmentRepo;
import com.example.Employee.Management.System.repository.EmployeeRepo;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class CompanyService {
    private final CompanyRepo companies;
    private final DepartmentRepo departments;
    private final EmployeeRepo employees;
    private final CompanyMembershipRepo memberships;
    private final TenantAccessService tenantAccess;
    private final AuditService audit;
    public CompanyService(CompanyRepo companies, DepartmentRepo departments, EmployeeRepo employees,
                          CompanyMembershipRepo memberships, TenantAccessService tenantAccess, AuditService audit) {
        this.companies = companies; this.departments = departments; this.employees = employees;
        this.memberships = memberships; this.tenantAccess = tenantAccess; this.audit=audit;
    }

    @Transactional
    public CompanyResponse create(String name) {
        String normalized = name.trim();
        if (companies.companyNameExists(normalized)) throw new IllegalArgumentException("Company name already exists");
        Company company = new Company(); company.setCompany_name(normalized); company.setNumberOfDepartments(0); company.setNumberOfEmployees(0);
        Company saved = companies.save(company);
        var actor = tenantAccess.currentUser();
        MembershipRole membershipRole = actor.getRole() == Role.ADMIN ? MembershipRole.OWNER : MembershipRole.HR_ADMIN;
        memberships.save(new CompanyMembership(saved, actor, membershipRole));
        audit.record(saved.getId(),"company.created","Company",saved.getId(),"Created company workspace");
        return toResponse(saved);
    }

    public UUID getCompanyIdByName(String name) {
        Company company = companies.findByCompanyName(name).orElseThrow(() -> new EntityNotFoundException("Company not found"));
        tenantAccess.requireMembership(company.getId());
        return company.getId();
    }

    public List<CompanyResponse> list() { return memberships.findActiveCompaniesForUser(tenantAccess.currentUser().getUsername()).stream().map(m -> toResponse(m.getCompany())).toList(); }
    public List<MembershipResponse> workspaces() { return memberships.findActiveCompaniesForUser(tenantAccess.currentUser().getUsername()).stream().map(m -> new MembershipResponse(m.getCompany().getId(), m.getCompany().getCompany_name(), m.getRole())).toList(); }
    public CompanyResponse get(UUID id) { tenantAccess.requireMembership(id); return toResponse(companies.findById(id).orElseThrow(() -> new EntityNotFoundException("Company not found"))); }

    @Transactional
    public CompanyResponse update(UUID id, String name) {
        tenantAccess.requireMembership(id, MembershipRole.OWNER, MembershipRole.HR_ADMIN);
        Company company = companies.findById(id).orElseThrow(() -> new EntityNotFoundException("Company not found"));
        String normalized = name.trim();
        if (!company.getCompany_name().equalsIgnoreCase(normalized) && companies.companyNameExists(normalized))
            throw new IllegalArgumentException("Company name already exists");
        company.setCompany_name(normalized);
        Company saved=companies.save(company);
        audit.record(id,"company.updated","Company",id,"Updated company settings");
        return toResponse(saved);
    }

    @Transactional
    public void delete(UUID id) {
        tenantAccess.requireMembership(id, MembershipRole.OWNER);
        Company company = companies.findById(id).orElseThrow(() -> new EntityNotFoundException("Company not found"));
        company.setActive(false);
        memberships.findAllByCompanyId(id).forEach(membership -> membership.setActive(false));
        audit.record(id,"company.archived","Company",id,"Archived company workspace");
    }

    private CompanyResponse toResponse(Company c) {
        return new CompanyResponse(c.getId(), c.getCompany_name(), (int) departments.countByCompanyId(c.getId()), (int) employees.countByCompanyId(c.getId()));
    }
}
