
package com.vertexone.prod.security.service;

import com.vertexone.prod.membership.entity.Membership;
import com.vertexone.prod.membership.enums.MembershipRole;
import com.vertexone.prod.membership.service.OrganizationAuthorizationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SeparationOfDutiesServiceTest {

    @Mock
    private OrganizationAuthorizationService authorizationService;

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private Membership membership;

    @InjectMocks
    private SeparationOfDutiesService separationOfDutiesService;

    private UUID organizationId;
    private UUID actorUserId;
    private UUID creatorUserId;

    private final String actorEmail = "approver@example.com";

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        actorUserId = UUID.randomUUID();
        creatorUserId = UUID.randomUUID();

        when(authorizationService.requireActiveMembership(
                actorEmail, organizationId
        )).thenReturn(membership);

        when(membership.getUser().getId()).thenReturn(actorUserId);
    }

    @Test
    void financeApproverShouldBeAllowed() {
        when(membership.getRole()).thenReturn(MembershipRole.FINANCE_MANAGER);

        assertDoesNotThrow(() ->
                separationOfDutiesService.requireFinanceApprover(
                        actorEmail, organizationId, creatorUserId
                )
        );
    }

    @Test
    void ownerShouldBeAllowedToApproveFinanceTransaction() {
        when(membership.getRole()).thenReturn(MembershipRole.OWNER);

        assertDoesNotThrow(() ->
                separationOfDutiesService.requireFinanceApprover(
                        actorEmail, organizationId, creatorUserId
                )
        );
    }

    @Test
    void financeCreatorMustNotApproveOwnTransaction() {
        when(membership.getRole()).thenReturn(MembershipRole.FINANCE_MANAGER);

        assertThrows(AccessDeniedException.class, () ->
                separationOfDutiesService.requireFinanceApprover(
                        actorEmail, organizationId, actorUserId
                )
        );
    }

    @Test
    void memberMustNotApproveFinanceTransaction() {
        when(membership.getRole()).thenReturn(MembershipRole.MEMBER);

        assertThrows(AccessDeniedException.class, () ->
                separationOfDutiesService.requireFinanceApprover(
                        actorEmail, organizationId, creatorUserId
                )
        );
    }

    @Test
    void procurementManagerShouldBeAllowedToApprovePurchaseOrder() {
        when(membership.getRole()).thenReturn(
                MembershipRole.PROCUREMENT_MANAGER
        );

        assertDoesNotThrow(() ->
                separationOfDutiesService.requireProcurementApprover(
                        actorEmail, organizationId, creatorUserId
                )
        );
    }

    @Test
    void procurementCreatorMustNotApproveOwnTransaction() {
        when(membership.getRole()).thenReturn(
                MembershipRole.PROCUREMENT_MANAGER
        );

        assertThrows(AccessDeniedException.class, () ->
                separationOfDutiesService.requireProcurementApprover(
                        actorEmail, organizationId, actorUserId
                )
        );
    }

    @Test
    void financeManagerMustNotApproveProcurementTransaction() {
        when(membership.getRole()).thenReturn(
                MembershipRole.FINANCE_MANAGER
        );

        assertThrows(AccessDeniedException.class, () ->
                separationOfDutiesService.requireProcurementApprover(
                        actorEmail, organizationId, creatorUserId
                )
        );
    }

    @Test
    void nullCreatorShouldNotTriggerSelfApprovalCheck() {
        when(membership.getRole()).thenReturn(MembershipRole.ADMIN);

        assertDoesNotThrow(() ->
                separationOfDutiesService.requireFinanceApprover(
                        actorEmail, organizationId, null
                )
        );
    }
}
