package com.example.Employee.Management.System.service;

import com.example.Employee.Management.System.dtos.AuditEventResponse;
import com.example.Employee.Management.System.models.*;
import com.example.Employee.Management.System.repository.AuditEventRepo;
import com.example.Employee.Management.System.repository.CompanyRepo;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class AuditService {
    private final AuditEventRepo events; private final CompanyRepo companies; private final TenantAccessService access;
    public AuditService(AuditEventRepo events,CompanyRepo companies,TenantAccessService access){this.events=events;this.companies=companies;this.access=access;}
    @Transactional
    public void record(UUID companyId,String action,String entityType,UUID entityId,String summary){
        Company company=companies.findById(companyId).orElseThrow(()->new EntityNotFoundException("Company not found"));
        events.save(new AuditEvent(company,access.currentUser(),action,entityType,entityId,summary));
    }
    public List<AuditEventResponse> list(UUID companyId){
        access.requireMembership(companyId,MembershipRole.OWNER,MembershipRole.HR_ADMIN);
        return events.findTop100ByCompanyIdOrderByOccurredAtDesc(companyId).stream().map(e->new AuditEventResponse(e.getId(),e.getActor()==null?"System":e.getActor().getName(),e.getAction(),e.getEntityType(),e.getEntityId(),e.getSummary(),e.getOccurredAt())).toList();
    }
}
