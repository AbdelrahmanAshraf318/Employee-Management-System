package com.example.Employee.Management.System.dtos;

import java.time.Instant;
import java.util.UUID;

public record AuditEventResponse(UUID id,String actor,String action,String entityType,UUID entityId,String summary,Instant occurredAt) { }
