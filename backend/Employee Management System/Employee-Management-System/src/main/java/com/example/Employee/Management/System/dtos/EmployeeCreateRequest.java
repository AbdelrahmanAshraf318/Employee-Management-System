package com.example.Employee.Management.System.dtos;

import com.example.Employee.Management.System.models.EmployeeStatus;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.UUID;

public record EmployeeCreateRequest(
        @NotBlank @Size(min = 4, max = 120) String name,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, max = 80) String username,
        @NotBlank @Size(min = 8, max = 100) String password,
        @NotBlank @Size(max = 120) String designation,
        @NotNull @PastOrPresent LocalDate hiredOn,
        @Size(max = 300) String address,
        @Pattern(regexp = "^[0-9]{11}$") String phoneNumber,
        @NotNull UUID departmentId,
        @DecimalMin("0.0") double workingHours,
        @DecimalMin("0.0") double hourlyRate,
        EmployeeStatus status) { }
