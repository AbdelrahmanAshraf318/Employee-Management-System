package com.example.Employee.Management.System.controller;

import com.example.Employee.Management.System.dtos.AuditEventResponse;
import com.example.Employee.Management.System.service.AuditService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/companies/{companyId}/audit")
public class AuditController {
    private final AuditService audit;
    public AuditController(AuditService audit){this.audit=audit;}
    @GetMapping public List<AuditEventResponse> list(@PathVariable UUID companyId){return audit.list(companyId);}
}
