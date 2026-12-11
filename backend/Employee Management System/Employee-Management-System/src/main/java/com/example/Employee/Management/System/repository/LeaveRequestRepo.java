package com.example.Employee.Management.System.repository;

import com.example.Employee.Management.System.models.LeaveRequest;
import com.example.Employee.Management.System.models.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LeaveRequestRepo extends JpaRepository<LeaveRequest, UUID> {
    List<LeaveRequest> findByEmployeeIdOrderBySubmittedAtDesc(UUID employeeId);
    List<LeaveRequest> findByCompanyIdAndStatusOrderBySubmittedAtAsc(UUID companyId, LeaveStatus status);
    List<LeaveRequest> findByCompanyIdOrderBySubmittedAtDesc(UUID companyId);
    Optional<LeaveRequest> findByIdAndCompanyId(UUID id, UUID companyId);
    @Query("select (count(l) > 0) from LeaveRequest l where l.employee.id=:employeeId and l.status in :statuses and l.startDate <= :endDate and l.endDate >= :startDate")
    boolean hasOverlappingRequest(@Param("employeeId") UUID employeeId, @Param("statuses") List<LeaveStatus> statuses,
                                  @Param("startDate") java.time.LocalDate startDate, @Param("endDate") java.time.LocalDate endDate);
}
