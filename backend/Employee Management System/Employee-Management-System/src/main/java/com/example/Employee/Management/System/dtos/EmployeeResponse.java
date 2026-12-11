package com.example.Employee.Management.System.dtos;

import com.example.Employee.Management.System.models.EmployeeStatus;
import java.time.LocalDate;
import java.util.UUID;

public record EmployeeResponse(UUID id, String name, String email, String username,
        String designation, LocalDate hiredOn, int daysEmployed, String address,
        String phoneNumber, EmployeeStatus status, DepartmentResponse department,
        double workingHours, double hourlyRate, double salary) { }
