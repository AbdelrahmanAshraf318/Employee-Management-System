package com.example.Employee.Management.System.repository;

import com.example.Employee.Management.System.models.CompanyMembership;
import com.example.Employee.Management.System.models.MembershipRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CompanyMembershipRepo extends JpaRepository<CompanyMembership, UUID> {
    @Query("select m from CompanyMembership m join fetch m.company where lower(m.user.username)=lower(:username) and m.active=true and m.company.active=true")
    List<CompanyMembership> findActiveCompaniesForUser(@Param("username") String username);

    @Query("select m from CompanyMembership m join fetch m.user where m.company.id=:companyId and m.user.id=:userId and m.active=true and m.company.active=true")
    Optional<CompanyMembership> findActiveMembership(@Param("companyId") UUID companyId, @Param("userId") UUID userId);

    @Query("select m from CompanyMembership m where m.company.id=:companyId and lower(m.user.username)=lower(:username) and m.active=true and m.company.active=true")
    Optional<CompanyMembership> findByCompanyAndUsername(@Param("companyId") UUID companyId, @Param("username") String username);

    boolean existsByCompanyIdAndUserId(UUID companyId, UUID userId);
    List<CompanyMembership> findAllByCompanyId(UUID companyId);
}
