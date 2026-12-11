package com.example.Employee.Management.System.repository;

import com.example.Employee.Management.System.models.AuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface AuditEventRepo extends JpaRepository<AuditEvent,UUID> {
    List<AuditEvent> findTop100ByCompanyIdOrderByOccurredAtDesc(UUID companyId);
}
