package com.vertexone.prod.audit.controller;

import com.vertexone.prod.audit.dto.response.AuditLogResponse;
import com.vertexone.prod.audit.service.AuditEventService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping(
        "/api/v1/organizations/{organizationId}/audit-logs"
)
public class AuditLogController {

    private final AuditEventService auditEventService;

    @GetMapping
    public Page<AuditLogResponse> getAuditLogs(

            @PathVariable UUID organizationId,

            @AuthenticationPrincipal UserDetails principal,

            @PageableDefault(
                    size = 20,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable

    ) {

        return auditEventService.getOrganizationAuditLogs(
                organizationId,
                principal.getUsername(),
                pageable
        );
    }
}