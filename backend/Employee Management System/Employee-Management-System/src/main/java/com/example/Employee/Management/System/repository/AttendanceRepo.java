package com.example.Employee.Management.System.repository;

import com.example.Employee.Management.System.models.AttendanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttendanceRepo extends JpaRepository<AttendanceRecord, UUID> {
    Optional<AttendanceRecord> findByEmployeeIdAndWorkDate(UUID employeeId, LocalDate workDate);
    List<AttendanceRecord> findByEmployeeIdAndWorkDateBetweenOrderByWorkDateDesc(UUID employeeId, LocalDate from, LocalDate to);
    List<AttendanceRecord> findByCompanyIdAndWorkDateBetweenOrderByWorkDateDesc(UUID companyId, LocalDate from, LocalDate to);
}
