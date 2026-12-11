package com.example.Employee.Management.System.service;

import com.example.Employee.Management.System.dtos.EmployeeCreateRequest;
import com.example.Employee.Management.System.dtos.EmployeeResponse;
import com.example.Employee.Management.System.dtos.EmployeeUpdateRequest;
import com.example.Employee.Management.System.models.*;
import com.example.Employee.Management.System.repository.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class EmployeeService {
    private final EmployeeRepo employees;
    private final CompanyRepo companies;
    private final DepartmentRepo departments;
    private final UserRepo users;
    private final CompanyMembershipRepo memberships;
    private final TenantAccessService tenantAccess;
    private final AuditService audit;
    private final PasswordEncoder passwords;

    public EmployeeService(EmployeeRepo employees, CompanyRepo companies, DepartmentRepo departments, UserRepo users,
                           CompanyMembershipRepo memberships, TenantAccessService tenantAccess, AuditService audit, PasswordEncoder passwords) {
        this.employees = employees;
        this.companies = companies;
        this.departments = departments;
        this.users = users;
        this.memberships = memberships;
        this.tenantAccess = tenantAccess;
        this.audit = audit;
        this.passwords = passwords;
    }

    @Transactional
    public EmployeeResponse create(UUID companyId, EmployeeCreateRequest request) {
        tenantAccess.requireMembership(companyId, MembershipRole.OWNER, MembershipRole.HR_ADMIN, MembershipRole.MANAGER);
        Company company = companies.findById(companyId).orElseThrow(() -> new EntityNotFoundException("Company not found"));
        Department department = departments.findByIdAndCompanyId(request.departmentId(), companyId)
                .orElseThrow(() -> new IllegalArgumentException("Department does not belong to this company"));
        if (users.existsByUsernameIgnoreCase(request.username()) || users.existsByEmailIgnoreCase(request.email()))
            throw new IllegalArgumentException("Username or email is already registered");
        Employee employee = new Employee();
        employee.setName(request.name().trim()); employee.setEmail(request.email().trim().toLowerCase());
        employee.setUsername(request.username().trim()); employee.setPassword(passwords.encode(request.password()));
        employee.setRole(Role.EMPLOYEE); employee.setDesignation(request.designation().trim());
        employee.setHiredOn(request.hiredOn()); employee.setAddress(request.address()); employee.setPhoneNumber(request.phoneNumber());
        employee.setDepartment(department); employee.setCompany(company); employee.setWorkingHours(request.workingHours());
        employee.setHourly_rate(request.hourlyRate()); employee.setSalary(request.workingHours() * request.hourlyRate());
        employee.setStatus(request.status() == null ? EmployeeStatus.Hired : request.status());
        Employee saved = employees.save(employee);
        memberships.save(new CompanyMembership(company, saved, MembershipRole.EMPLOYEE));
        audit.record(companyId,"employee.created","Employee",saved.getId(),"Created employee profile for " + saved.getName());
        company.setNumberOfEmployees((int) employees.countByCompanyIdAndEnabledTrue(companyId));
        department.setNumberOfEmployees((int) employees.countByDepartmentIdAndEnabledTrue(department.getId()));
        return toResponse(saved);
    }

    public List<EmployeeResponse> list(UUID companyId) {
        tenantAccess.requireMembership(companyId, MembershipRole.OWNER, MembershipRole.HR_ADMIN, MembershipRole.MANAGER, MembershipRole.PAYROLL);
        companies.findById(companyId).orElseThrow(() -> new EntityNotFoundException("Company not found"));
        return employees.findByCompanyIdAndEnabledTrue(companyId).stream().map(this::toResponse).toList();
    }

    public EmployeeResponse get(UUID companyId, UUID employeeId) {
        tenantAccess.requireMembership(companyId, MembershipRole.OWNER, MembershipRole.HR_ADMIN, MembershipRole.MANAGER, MembershipRole.PAYROLL);
        return toResponse(find(companyId, employeeId));
    }

    @Transactional
    public EmployeeResponse update(UUID companyId, UUID employeeId, EmployeeUpdateRequest request) {
        tenantAccess.requireMembership(companyId, MembershipRole.OWNER, MembershipRole.HR_ADMIN, MembershipRole.MANAGER);
        Employee employee = find(companyId, employeeId);
        if (request.email() != null && users.existsByEmailIgnoreCaseAndIdNot(request.email().trim(), employeeId))
            throw new IllegalArgumentException("Email is already registered");
        if (request.name() != null) employee.setName(request.name().trim());
        if (request.email() != null) employee.setEmail(request.email().trim().toLowerCase());
        if (request.designation() != null) employee.setDesignation(request.designation().trim());
        if (request.address() != null) employee.setAddress(request.address());
        if (request.phoneNumber() != null) employee.setPhoneNumber(request.phoneNumber());
        if (request.departmentId() != null) {
            Department department = departments.findByIdAndCompanyId(request.departmentId(), companyId)
                    .orElseThrow(() -> new IllegalArgumentException("Department does not belong to this company"));
            Department oldDepartment = employee.getDepartment();
            employee.setDepartment(department);
            employees.saveAndFlush(employee);
            oldDepartment.setNumberOfEmployees((int) employees.countByDepartmentIdAndEnabledTrue(oldDepartment.getId()));
            department.setNumberOfEmployees((int) employees.countByDepartmentIdAndEnabledTrue(department.getId()));
        }
        Employee saved = employees.save(employee);
        audit.record(companyId,"employee.updated","Employee",saved.getId(),"Updated employee profile");
        return toResponse(saved);
    }

    @Transactional
    public void delete(UUID companyId, UUID employeeId) {
        tenantAccess.requireMembership(companyId, MembershipRole.OWNER, MembershipRole.HR_ADMIN);
        Employee employee = find(companyId, employeeId);
        Department department = employee.getDepartment();
        employee.setEnabled(false);
        memberships.findByCompanyAndUsername(companyId, employee.getUsername()).ifPresent(membership -> membership.setActive(false));
        companies.findById(companyId).ifPresent(company -> company.setNumberOfEmployees((int) employees.countByCompanyIdAndEnabledTrue(companyId)));
        department.setNumberOfEmployees(Math.max(0, (int) employees.countByDepartmentIdAndEnabledTrue(department.getId())));
        audit.record(companyId,"employee.offboarded","Employee",employeeId,"Deactivated employee account " + employee.getUsername());
    }

    private Employee find(UUID companyId, UUID employeeId) {
        Employee employee = employees.findById(employeeId).orElseThrow(() -> new EntityNotFoundException("Employee not found"));
        if (!employee.getCompany().getId().equals(companyId)) throw new EntityNotFoundException("Employee not found in company");
        return employee;
    }

    private EmployeeResponse toResponse(Employee e) {
        return new EmployeeResponse(e.getId(), e.getName(), e.getEmail(), e.getUsername(), e.getDesignation(), e.getHiredOn(),
                e.getDaysEmployed(), e.getAddress(), e.getPhoneNumber(), e.getStatus(),
                new com.example.Employee.Management.System.dtos.DepartmentResponse(e.getDepartment().getId(), e.getCompany().getId(),
                        e.getDepartment().getDept_name(), (int) employees.countByDepartmentId(e.getDepartment().getId())),
                e.getWorkingHours(), e.getHourly_rate(), e.getSalary());
    }
}
