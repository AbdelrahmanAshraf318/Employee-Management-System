package com.example.Employee.Management.System.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CompanyNameRequest(@NotBlank @Size(max = 160) String company_name) { }
