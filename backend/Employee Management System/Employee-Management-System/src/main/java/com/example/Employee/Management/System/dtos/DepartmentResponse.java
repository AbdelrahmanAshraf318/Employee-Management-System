package com.example.Employee.Management.System.dtos;

import java.util.UUID;

public record DepartmentResponse(UUID id, UUID companyId, String dept_name, int numberOfEmployees) { }
