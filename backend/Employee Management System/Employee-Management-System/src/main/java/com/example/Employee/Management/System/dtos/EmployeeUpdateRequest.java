package com.example.Employee.Management.System.dtos;

import jakarta.validation.constraints.*;
import java.util.UUID;

public record EmployeeUpdateRequest(@Email String email, @Size(min = 4, max = 120) String name,
        @Size(max = 120) String designation, @Size(max = 300) String address,
        @Pattern(regexp = "^[0-9]{11}$") String phoneNumber, UUID departmentId) { }
