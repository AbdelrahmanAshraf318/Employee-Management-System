package com.example.Employee.Management.System.dtos;

import com.example.Employee.Management.System.models.Role;
import java.util.UUID;

public record UserResponse(UUID id, String name, String email, String username, Role role) { }
