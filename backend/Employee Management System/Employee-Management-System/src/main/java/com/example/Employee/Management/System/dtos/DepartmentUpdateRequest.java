package com.example.Employee.Management.System.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DepartmentUpdateRequest(@NotBlank @Size(max = 120) String dept_name) { }
