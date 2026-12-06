package com.vertexone.prod.audit.aspect;

import com.vertexone.prod.audit.enums.AuditOutcome;
import com.vertexone.prod.audit.service.AuditEventService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Set;
import java.util.UUID;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditLoggingAspect {

    private final AuditEventService auditEventService;

    private static final Set<String> WRITE_PREFIXES = Set.of(
            "create",
            "update",
            "delete",
            "remove",
            "approve",
            "reject",
            "submit",
            "cancel",
            "receive",
            "issue",
            "transfer",
            "adjust",
            "record",
            "invite",
            "accept",
            "complete",
            "send",
            "acknowledge",
            "change",
            "deactivate",
            "activate"
    );

    @Around(
            "execution(public * com.vertexone.prod..service..*(..))"
                    + " && !within(com.vertexone.prod.audit..*)"
    )
    public Object auditServiceOperation(
            ProceedingJoinPoint joinPoint
    ) throws Throwable {

        MethodSignature signature =
                (MethodSignature) joinPoint.getSignature();

        String methodName = signature.getMethod().getName();

        if (!isWriteOperation(methodName)) {
            return joinPoint.proceed();
        }

        UUID organizationId = extractOrganizationId(
                joinPoint.getArgs()
        );

        UUID resourceId = extractResourceId(
                joinPoint.getArgs()
        );

        String actorEmail = getActorEmail();

        String resourceType = joinPoint
                .getTarget()
                .getClass()
                .getSimpleName()
                .replaceAll("\\$\\$.*", "")
                .replaceAll("Service$", "");

        String action = methodName
                .replaceAll("([a-z])([A-Z])", "$1_$2")
                .toUpperCase();

        try {

            Object result = joinPoint.proceed();

            recordSafely(
                    organizationId,
                    actorEmail,
                    action,
                    resourceType,
                    resourceId,
                    AuditOutcome.SUCCESS,
                    null
            );

            return result;

        } catch (Throwable exception) {

            recordSafely(
                    organizationId,
                    actorEmail,
                    action,
                    resourceType,
                    resourceId,
                    AuditOutcome.FAILURE,
                    exception.getClass().getSimpleName()
            );

            throw exception;
        }
    }

    private boolean isWriteOperation(String methodName) {

        return WRITE_PREFIXES.stream()
                .anyMatch(methodName::startsWith);
    }

    private UUID extractOrganizationId(Object[] arguments) {

        return Arrays.stream(arguments)
                .filter(UUID.class::isInstance)
                .map(UUID.class::cast)
                .findFirst()
                .orElse(null);
    }

    private UUID extractResourceId(Object[] arguments) {

        UUID[] identifiers = Arrays.stream(arguments)
                .filter(UUID.class::isInstance)
                .map(UUID.class::cast)
                .toArray(UUID[]::new);

        if (identifiers.length < 2) {
            return null;
        }

        return identifiers[identifiers.length - 1];
    }

    private String getActorEmail() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            return "SYSTEM";
        }

        return authentication.getName();
    }

    private void recordSafely(
            UUID organizationId,
            String actorEmail,
            String action,
            String resourceType,
            UUID resourceId,
            AuditOutcome outcome,
            String failureType
    ) {

        try {

            auditEventService.record(
                    organizationId,
                    actorEmail,
                    action,
                    resourceType,
                    resourceId,
                    outcome,
                    failureType
            );

        } catch (Exception exception) {

            log.error(
                    "Failed to persist audit event for action {} on {}",
                    action,
                    resourceType,
                    exception
            );
        }
    }
}