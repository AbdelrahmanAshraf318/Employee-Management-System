package com.example.Employee.Management.System.dtos;

import com.example.Employee.Management.System.models.MembershipRole;
import java.util.UUID;

public record MembershipResponse(UUID companyId, String companyName, MembershipRole role) { }
