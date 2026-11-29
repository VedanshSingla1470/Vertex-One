package com.vertexone.prod.finance.service;

import com.vertexone.prod.membership.entity.Membership;
import com.vertexone.prod.membership.enums.MembershipRole;
import com.vertexone.prod.membership.service.OrganizationAuthorizationService;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;

@Service
public class FinanceAuthorizationService {

    private static final Set<MembershipRole> FINANCE_ROLES = Set.of(
            MembershipRole.OWNER,
            MembershipRole.ADMIN,
            MembershipRole.FINANCE_MANAGER
    );

    private final OrganizationAuthorizationService authorizationService;

    public FinanceAuthorizationService(
            OrganizationAuthorizationService authorizationService) {

        this.authorizationService = authorizationService;
    }

    public Membership requireActiveMembership(
            String actorEmail,
            UUID organizationId) {

        return authorizationService.requireActiveMembership(
                actorEmail,
                organizationId
        );
    }

    public Membership requireFinanceAccess(
            String actorEmail,
            UUID organizationId) {

        Membership membership = requireActiveMembership(
                actorEmail,
                organizationId
        );

        if (!FINANCE_ROLES.contains(membership.getRole())) {

            throw new AccessDeniedException(
                    "You do not have permission to manage finance records."
            );
        }

        return membership;
    }
}