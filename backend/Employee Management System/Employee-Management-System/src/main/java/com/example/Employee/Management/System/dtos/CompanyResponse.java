package com.example.Employee.Management.System.dtos;

import java.util.UUID;

public record CompanyResponse(UUID id, String company_name, int numberOfDepartments, int numberOfEmployees) { }
