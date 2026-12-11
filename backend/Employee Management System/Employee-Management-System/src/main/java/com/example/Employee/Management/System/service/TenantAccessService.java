package com.example.Employee.Management.System.service;

import com.example.Employee.Management.System.models.CompanyMembership;
import com.example.Employee.Management.System.models.MembershipRole;
import com.example.Employee.Management.System.models.User;
import com.example.Employee.Management.System.repository.CompanyMembershipRepo;
import com.example.Employee.Management.System.repository.UserRepo;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.UUID;

@Service
public class TenantAccessService {
    private final CompanyMembershipRepo memberships;
    private final UserRepo users;
    public TenantAccessService(CompanyMembershipRepo memberships, UserRepo users) { this.memberships = memberships; this.users = users; }

    public User currentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return users.findByUsername(username).orElseThrow(() -> new AccessDeniedException("Authenticated user was not found"));
    }

    public CompanyMembership requireMembership(UUID companyId, MembershipRole... allowedRoles) {
        User user = currentUser();
        CompanyMembership membership = memberships.findActiveMembership(companyId, user.getId())
                .orElseThrow(() -> new AccessDeniedException("You do not have access to this company"));
        if (allowedRoles.length > 0 && Arrays.stream(allowedRoles).noneMatch(role -> role == membership.getRole()))
            throw new AccessDeniedException("Your company role does not allow this action");
        return membership;
    }
}
