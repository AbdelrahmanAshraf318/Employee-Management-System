package com.example.Employee.Management.System.dtos;

import com.example.Employee.Management.System.models.LeaveStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record LeaveResponse(UUID id, UUID employeeId, String employeeName, String leaveType,
        LocalDate startDate, LocalDate endDate, long days, String reason, LeaveStatus status,
        Instant submittedAt, String reviewedBy, Instant reviewedAt, String reviewNote) { }
