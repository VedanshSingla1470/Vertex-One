CREATE TABLE app.audit_events
(
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    organization_id UUID,

    actor_email     VARCHAR(320) NOT NULL,

    action          VARCHAR(100) NOT NULL,

    resource_type   VARCHAR(150) NOT NULL,

    resource_id     UUID,

    outcome         VARCHAR(20) NOT NULL,

    failure_type    VARCHAR(255),

    created_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_audit_events_organization
        FOREIGN KEY (organization_id)
            REFERENCES app.organizations (id),

    CONSTRAINT chk_audit_events_outcome
        CHECK (outcome IN ('SUCCESS', 'FAILURE'))
);

CREATE INDEX idx_audit_events_organization_created
    ON app.audit_events (organization_id, created_at DESC);

CREATE INDEX idx_audit_events_actor
    ON app.audit_events (actor_email);

CREATE INDEX idx_audit_events_resource
    ON app.audit_events (resource_type, resource_id);

CREATE INDEX idx_audit_events_action
    ON app.audit_events (action);