package com.example.Employee.Management.System.service;

import com.example.Employee.Management.System.dtos.AttendanceResponse;
import com.example.Employee.Management.System.models.*;
import com.example.Employee.Management.System.repository.AttendanceRepo;
import com.example.Employee.Management.System.repository.CompanyRepo;
import com.example.Employee.Management.System.repository.EmployeeRepo;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class AttendanceService {
    private final AttendanceRepo attendance;
    private final EmployeeRepo employees;
    private final CompanyRepo companies;
    private final TenantAccessService access;
    private final AuditService audit;
    private final ZoneId zone;
    public AttendanceService(AttendanceRepo attendance, EmployeeRepo employees, CompanyRepo companies, TenantAccessService access, AuditService audit,
                             @Value("${app.time-zone:Africa/Cairo}") String timeZone) {
        this.attendance=attendance; this.employees=employees; this.companies=companies; this.access=access; this.audit=audit; this.zone=ZoneId.of(timeZone);
    }

    @Transactional
    public AttendanceResponse clockIn(UUID companyId) {
        CompanyMembership membership=access.requireMembership(companyId);
        Employee employee=employees.findById(membership.getUser().getId()).filter(Employee::isEnabled)
                .orElseThrow(() -> new AccessDeniedException("Only active employees can clock in"));
        LocalDateTime now=LocalDateTime.now(zone);
        if(attendance.findByEmployeeIdAndWorkDate(employee.getId(), now.toLocalDate()).isPresent()) throw new IllegalArgumentException("You already clocked in today");
        Company company=companies.findById(companyId).orElseThrow(() -> new EntityNotFoundException("Company not found"));
        AttendanceRecord saved=attendance.save(new AttendanceRecord(company, employee, now.toLocalDate(), now));
        audit.record(companyId,"attendance.clocked_in","Attendance",saved.getId(),employee.getName() + " clocked in");
        return response(saved);
    }

    @Transactional
    public AttendanceResponse clockOut(UUID companyId, String note) {
        CompanyMembership membership=access.requireMembership(companyId);
        Employee employee=employees.findById(membership.getUser().getId()).filter(Employee::isEnabled)
                .orElseThrow(() -> new AccessDeniedException("Only active employees can clock out"));
        LocalDate today=LocalDate.now(zone);
        AttendanceRecord record=attendance.findByEmployeeIdAndWorkDate(employee.getId(), today).orElseThrow(() -> new IllegalArgumentException("Clock in before clocking out"));
        if(record.getClockOut()!=null) throw new IllegalArgumentException("You already clocked out today");
        LocalDateTime now=LocalDateTime.now(zone);
        if(now.isBefore(record.getClockIn())) throw new IllegalArgumentException("Clock-out time cannot be before clock-in time");
        record.clockOut(now, note);
        AttendanceRecord saved=attendance.save(record);
        audit.record(companyId,"attendance.clocked_out","Attendance",saved.getId(),employee.getName() + " clocked out");
        return response(saved);
    }

    public List<AttendanceResponse> mine(UUID companyId, LocalDate from, LocalDate to) {
        CompanyMembership membership=access.requireMembership(companyId);
        Employee employee=employees.findById(membership.getUser().getId()).filter(Employee::isEnabled)
                .orElseThrow(() -> new AccessDeniedException("No active employee profile is linked to this account"));
        return attendance.findByEmployeeIdAndWorkDateBetweenOrderByWorkDateDesc(employee.getId(), from, to).stream().map(this::response).toList();
    }

    public List<AttendanceResponse> company(UUID companyId, LocalDate from, LocalDate to) {
        access.requireMembership(companyId, MembershipRole.OWNER, MembershipRole.HR_ADMIN, MembershipRole.MANAGER);
        return attendance.findByCompanyIdAndWorkDateBetweenOrderByWorkDateDesc(companyId, from, to).stream().map(this::response).toList();
    }

    private AttendanceResponse response(AttendanceRecord r) {
        long minutes=r.getClockOut()==null?0:ChronoUnit.MINUTES.between(r.getClockIn(),r.getClockOut());
        return new AttendanceResponse(r.getId(),r.getEmployee().getId(),r.getEmployee().getName(),r.getWorkDate(),r.getClockIn(),r.getClockOut(),minutes,r.getEmployeeNote());
    }
}
