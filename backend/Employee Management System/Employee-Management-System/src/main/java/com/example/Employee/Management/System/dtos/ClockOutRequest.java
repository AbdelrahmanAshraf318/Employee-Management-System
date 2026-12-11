package com.example.Employee.Management.System.dtos;

import jakarta.validation.constraints.Size;

public record ClockOutRequest(@Size(max=500) String note) { }
