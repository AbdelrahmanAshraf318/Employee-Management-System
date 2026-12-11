package com.example.Employee.Management.System.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record LeaveCreateRequest(@NotBlank @Size(max=60) String leaveType, @NotNull LocalDate startDate,
        @NotNull LocalDate endDate, @NotBlank @Size(max=1000) String reason) { }
