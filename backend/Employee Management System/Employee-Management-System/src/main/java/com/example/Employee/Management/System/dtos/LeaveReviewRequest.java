package com.example.Employee.Management.System.dtos;

import com.example.Employee.Management.System.models.LeaveStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LeaveReviewRequest(@NotNull LeaveStatus status, @Size(max=1000) String reviewNote) { }
