package com.vertexone.prod.audit.service;

import com.vertexone.prod.audit.dto.response.AuditLogResponse;
import com.vertexone.prod.audit.entity.AuditEvent;
import com.vertexone.prod.audit.enums.AuditOutcome;
import com.vertexone.prod.audit.repository.AuditEventRepository;
import com.vertexone.prod.membership.service.OrganizationAuthorizationService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditEventService {

    private final AuditEventRepository auditEventRepository;

    private final OrganizationAuthorizationService authorizationService;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(
            UUID organizationId,
            String actorEmail,
            String action,
            String resourceType,
            UUID resourceId,
            AuditOutcome outcome,
            String failureType
    ) {

        AuditEvent event = AuditEvent.builder()
                .organizationId(organizationId)
                .actorEmail(actorEmail)
                .action(action)
                .resourceType(resourceType)
                .resourceId(resourceId)
                .outcome(outcome)
                .failureType(failureType)
                .build();

        auditEventRepository.save(event);
    }

    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getOrganizationAuditLogs(
            UUID organizationId,
            String actorEmail,
            Pageable pageable
    ) {

        authorizationService.requireOwnerOrAdmin(
                actorEmail,
                organizationId
        );

        return auditEventRepository
                .findAllByOrganizationId(organizationId, pageable)
                .map(this::mapToResponse);
    }

    private AuditLogResponse mapToResponse(AuditEvent event) {

        return new AuditLogResponse(
                event.getId(),
                event.getOrganizationId(),
                event.getActorEmail(),
                event.getAction(),
                event.getResourceType(),
                event.getResourceId(),
                event.getOutcome(),
                event.getFailureType(),
                event.getCreatedAt()
        );
    }
}