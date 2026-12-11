package com.example.Employee.Management.System.service;

import com.example.Employee.Management.System.dtos.DepartmentResponse;
import com.example.Employee.Management.System.models.Company;
import com.example.Employee.Management.System.models.Department;
import com.example.Employee.Management.System.models.MembershipRole;
import com.example.Employee.Management.System.repository.CompanyRepo;
import com.example.Employee.Management.System.repository.DepartmentRepo;
import com.example.Employee.Management.System.repository.EmployeeRepo;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class DepartmentService {
    private final DepartmentRepo departments;
    private final CompanyRepo companies;
    private final EmployeeRepo employees;
    private final TenantAccessService tenantAccess;
    private final AuditService audit;
    public DepartmentService(DepartmentRepo departments, CompanyRepo companies, EmployeeRepo employees, TenantAccessService tenantAccess, AuditService audit) {
        this.departments = departments; this.companies = companies; this.employees = employees; this.tenantAccess = tenantAccess; this.audit=audit;
    }

    public List<DepartmentResponse> list(UUID companyId) {
        tenantAccess.requireMembership(companyId);
        companies.findById(companyId).orElseThrow(() -> new EntityNotFoundException("Company not found"));
        return departments.findByCompanyId(companyId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public DepartmentResponse create(UUID companyId, String name) {
        tenantAccess.requireMembership(companyId, MembershipRole.OWNER, MembershipRole.HR_ADMIN, MembershipRole.MANAGER);
        Company company = companies.findById(companyId).orElseThrow(() -> new EntityNotFoundException("Company not found"));
        String normalized = name.trim();
        if (departments.departmentNameExists(companyId, normalized)) throw new IllegalArgumentException("Department name already exists in this company");
        Department department = new Department(); department.setDept_name(normalized); department.setCompany(company); department.setNumberOfEmployees(0);
        Department saved = departments.save(department);
        company.setNumberOfDepartments((int) departments.countByCompanyId(companyId));
        audit.record(companyId,"department.created","Department",saved.getId(),"Created department " + saved.getDept_name());
        return toResponse(saved);
    }

    @Transactional
    public DepartmentResponse update(UUID companyId, UUID departmentId, String name) {
        tenantAccess.requireMembership(companyId, MembershipRole.OWNER, MembershipRole.HR_ADMIN, MembershipRole.MANAGER);
        Department department = departments.findByIdAndCompanyId(departmentId, companyId).orElseThrow(() -> new EntityNotFoundException("Department not found"));
        String normalized = name.trim();
        if (!department.getDept_name().equalsIgnoreCase(normalized) && departments.departmentNameExists(companyId, normalized))
            throw new IllegalArgumentException("Department name already exists in this company");
        department.setDept_name(normalized);
        Department saved=departments.save(department);
        audit.record(companyId,"department.renamed","Department",saved.getId(),"Renamed department");
        return toResponse(saved);
    }

    @Transactional
    public void delete(UUID companyId, UUID departmentId) {
        tenantAccess.requireMembership(companyId, MembershipRole.OWNER, MembershipRole.HR_ADMIN);
        Department department = departments.findByIdAndCompanyId(departmentId, companyId).orElseThrow(() -> new EntityNotFoundException("Department not found"));
        if (employees.countByDepartmentId(departmentId) > 0) throw new IllegalArgumentException("Move or remove department employees before deleting it");
        departments.delete(department);
        companies.findById(companyId).ifPresent(company -> company.setNumberOfDepartments((int) departments.countByCompanyId(companyId)));
        audit.record(companyId,"department.deleted","Department",departmentId,"Deleted empty department " + department.getDept_name());
    }

    private DepartmentResponse toResponse(Department d) {
        return new DepartmentResponse(d.getId(), d.getCompany().getId(), d.getDept_name(), (int) employees.countByDepartmentIdAndEnabledTrue(d.getId()));
    }
}
