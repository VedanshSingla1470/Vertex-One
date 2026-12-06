package com.vertexone.prod.audit.dto.response;

import com.vertexone.prod.audit.enums.AuditOutcome;

import java.time.Instant;
import java.util.UUID;

public record AuditLogResponse(

        UUID id,

        UUID organizationId,

        String actorEmail,

        String action,

        String resourceType,

        UUID resourceId,

        AuditOutcome outcome,

        String failureType,

        Instant createdAt

) {}