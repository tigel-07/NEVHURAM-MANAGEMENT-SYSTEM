CREATE TABLE client (
    id UUID PRIMARY KEY,
    name VARCHAR(160) NOT NULL,
    phone VARCHAR(64) NOT NULL,
    email VARCHAR(254),
    address VARCHAR(500),
    notes VARCHAR(5000),
    archived_at TIMESTAMP WITH TIME ZONE,
    archived_by_id UUID REFERENCES staff_account (id),
    created_by_id UUID NOT NULL REFERENCES staff_account (id),
    updated_by_id UUID NOT NULL REFERENCES staff_account (id),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX client_active_name_idx ON client (name) WHERE archived_at IS NULL;
CREATE INDEX client_archived_at_idx ON client (archived_at);
