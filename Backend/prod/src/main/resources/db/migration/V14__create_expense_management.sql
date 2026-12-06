CREATE TABLE app.expenses
(
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    organization_id     UUID NOT NULL,
    expense_number      VARCHAR(60) NOT NULL,

    category            VARCHAR(100) NOT NULL,
    description         VARCHAR(1000) NOT NULL,

    amount              NUMERIC(19, 4) NOT NULL,
    currency_code       CHAR(3) NOT NULL DEFAULT 'INR',

    expense_date        DATE NOT NULL,
    payment_method      VARCHAR(40),
    reference_number    VARCHAR(150),

    receipt_url         VARCHAR(2048),
    notes               TEXT,

    status              VARCHAR(20) NOT NULL DEFAULT 'DRAFT',

    created_by_user_id  UUID NOT NULL,
    approved_by_user_id UUID,
    approved_at         TIMESTAMPTZ,
    rejection_reason    VARCHAR(1000),

    created_at          TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_expenses_organization
        FOREIGN KEY (organization_id)
            REFERENCES app.organizations (id),

    CONSTRAINT fk_expenses_created_by
        FOREIGN KEY (created_by_user_id)
            REFERENCES app.users (id),

    CONSTRAINT fk_expenses_approved_by
        FOREIGN KEY (approved_by_user_id)
            REFERENCES app.users (id),

    CONSTRAINT uq_expenses_organization_number
        UNIQUE (organization_id, expense_number),

    CONSTRAINT chk_expenses_amount_positive
        CHECK (amount > 0),

    CONSTRAINT chk_expenses_status
        CHECK (
            status IN (
                       'DRAFT',
                       'SUBMITTED',
                       'APPROVED',
                       'REJECTED',
                       'CANCELLED'
                )
            )
);

CREATE INDEX idx_expenses_organization_date
    ON app.expenses (organization_id, expense_date DESC);

CREATE INDEX idx_expenses_organization_status
    ON app.expenses (organization_id, status);

CREATE INDEX idx_expenses_organization_category
    ON app.expenses (organization_id, category);

CREATE INDEX idx_expenses_created_by
    ON app.expenses (organization_id, created_by_user_id);