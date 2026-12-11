package com.example.Employee.Management.System.dtos;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record AttendanceResponse(UUID id, UUID employeeId, String employeeName, LocalDate workDate,
        LocalDateTime clockIn, LocalDateTime clockOut, long minutesWorked, String employeeNote) { }
