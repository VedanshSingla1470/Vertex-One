
CREATE TABLE app.vendor_invoices (
                                     id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                     organization_id UUID NOT NULL,
                                     vendor_id UUID NOT NULL,
                                     purchase_order_id UUID NOT NULL,

                                     invoice_number VARCHAR(100) NOT NULL,
                                     invoice_date DATE NOT NULL,
                                     due_date DATE,

                                     currency_code CHAR(3) NOT NULL DEFAULT 'INR',

                                     subtotal NUMERIC(19,4) NOT NULL DEFAULT 0,
                                     tax_total NUMERIC(19,4) NOT NULL DEFAULT 0,
                                     grand_total NUMERIC(19,4) NOT NULL DEFAULT 0,

                                     status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
                                     notes TEXT,

                                     submitted_at TIMESTAMPTZ,
                                     approved_at TIMESTAMPTZ,
                                     approved_by_user_id UUID,
                                     rejection_reason TEXT,

                                     created_by_user_id UUID NOT NULL,

                                     created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                     CONSTRAINT fk_vendor_invoice_organization
                                         FOREIGN KEY (organization_id)
                                             REFERENCES app.organizations(id),

                                     CONSTRAINT fk_vendor_invoice_vendor
                                         FOREIGN KEY (vendor_id)
                                             REFERENCES app.vendors(id),

                                     CONSTRAINT fk_vendor_invoice_purchase_order
                                         FOREIGN KEY (purchase_order_id)
                                             REFERENCES app.purchase_orders(id),

                                     CONSTRAINT fk_vendor_invoice_created_by
                                         FOREIGN KEY (created_by_user_id)
                                             REFERENCES app.users(id),

                                     CONSTRAINT fk_vendor_invoice_approved_by
                                         FOREIGN KEY (approved_by_user_id)
                                             REFERENCES app.users(id),

                                     CONSTRAINT uk_vendor_invoice_number
                                         UNIQUE (organization_id, vendor_id, invoice_number),

                                     CONSTRAINT chk_vendor_invoice_totals
                                         CHECK (
                                             subtotal >= 0
                                                 AND tax_total >= 0
                                                 AND grand_total >= 0
                                             ),

                                     CONSTRAINT chk_vendor_invoice_status
                                         CHECK (
                                             status IN (
                                                        'DRAFT',
                                                        'SUBMITTED',
                                                        'APPROVED',
                                                        'REJECTED',
                                                        'CANCELLED'
                                                 )
                                             ),

                                     CONSTRAINT chk_vendor_invoice_dates
                                         CHECK (due_date IS NULL OR due_date >= invoice_date)
);


CREATE TABLE app.vendor_invoice_items (
                                          id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                          organization_id UUID NOT NULL,
                                          invoice_id UUID NOT NULL,
                                          purchase_order_item_id UUID NOT NULL,
                                          product_id UUID NOT NULL,

                                          invoiced_quantity NUMERIC(19,4) NOT NULL,
                                          unit_price NUMERIC(19,4) NOT NULL,
                                          tax_rate NUMERIC(7,4) NOT NULL DEFAULT 0,

                                          line_subtotal NUMERIC(19,4) NOT NULL,
                                          tax_amount NUMERIC(19,4) NOT NULL,
                                          line_total NUMERIC(19,4) NOT NULL,

                                          notes TEXT,

                                          created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                          CONSTRAINT fk_invoice_item_organization
                                              FOREIGN KEY (organization_id)
                                                  REFERENCES app.organizations(id),

                                          CONSTRAINT fk_invoice_item_invoice
                                              FOREIGN KEY (invoice_id)
                                                  REFERENCES app.vendor_invoices(id),

                                          CONSTRAINT fk_invoice_item_purchase_order_item
                                              FOREIGN KEY (purchase_order_item_id)
                                                  REFERENCES app.purchase_order_items(id),

                                          CONSTRAINT fk_invoice_item_product
                                              FOREIGN KEY (product_id)
                                                  REFERENCES app.products(id),

                                          CONSTRAINT uk_invoice_purchase_order_item
                                              UNIQUE (invoice_id, purchase_order_item_id),

                                          CONSTRAINT chk_invoice_item_values
                                              CHECK (
                                                  invoiced_quantity > 0
                                                      AND unit_price >= 0
                                                      AND tax_rate >= 0
                                                      AND line_subtotal >= 0
                                                      AND tax_amount >= 0
                                                      AND line_total >= 0
                                                  )
);


CREATE TABLE app.invoice_payments (
                                      id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

                                      organization_id UUID NOT NULL,
                                      invoice_id UUID NOT NULL,

                                      payment_reference VARCHAR(150),
                                      payment_date DATE NOT NULL,

                                      amount NUMERIC(19,4) NOT NULL,
                                      currency_code CHAR(3) NOT NULL DEFAULT 'INR',
                                      payment_method VARCHAR(40) NOT NULL,

                                      notes TEXT,

                                      recorded_by_user_id UUID NOT NULL,

                                      created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                      CONSTRAINT fk_invoice_payment_organization
                                          FOREIGN KEY (organization_id)
                                              REFERENCES app.organizations(id),

                                      CONSTRAINT fk_invoice_payment_invoice
                                          FOREIGN KEY (invoice_id)
                                              REFERENCES app.vendor_invoices(id),

                                      CONSTRAINT fk_invoice_payment_user
                                          FOREIGN KEY (recorded_by_user_id)
                                              REFERENCES app.users(id),

                                      CONSTRAINT chk_invoice_payment_amount
                                          CHECK (amount > 0)
);


CREATE INDEX idx_vendor_invoices_organization
    ON app.vendor_invoices(organization_id);

CREATE INDEX idx_vendor_invoices_vendor
    ON app.vendor_invoices(organization_id, vendor_id);

CREATE INDEX idx_vendor_invoices_purchase_order
    ON app.vendor_invoices(organization_id, purchase_order_id);

CREATE INDEX idx_vendor_invoices_status
    ON app.vendor_invoices(organization_id, status);

CREATE INDEX idx_vendor_invoice_items_invoice
    ON app.vendor_invoice_items(invoice_id);

CREATE INDEX idx_invoice_payments_invoice
    ON app.invoice_payments(organization_id, invoice_id);
