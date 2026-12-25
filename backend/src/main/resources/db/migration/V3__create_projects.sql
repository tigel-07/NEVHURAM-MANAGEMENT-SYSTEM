CREATE TABLE company_project (
    id UUID PRIMARY KEY,
    project_reference VARCHAR(64) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    client_id UUID NOT NULL REFERENCES client (id),
    site_location VARCHAR(500) NOT NULL,
    work_description VARCHAR(5000) NOT NULL,
    responsible_staff_id UUID NOT NULL REFERENCES staff_account (id),
    start_date DATE,
    target_completion_date DATE,
    status VARCHAR(20) NOT NULL,
    archived_at TIMESTAMP WITH TIME ZONE,
    archived_by_id UUID REFERENCES staff_account (id),
    created_by_id UUID NOT NULL REFERENCES staff_account (id),
    updated_by_id UUID NOT NULL REFERENCES staff_account (id),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT company_project_status_check CHECK (status IN ('PLANNED', 'IN_PROGRESS', 'ON_HOLD', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT company_project_dates_check CHECK (target_completion_date IS NULL OR start_date IS NULL OR target_completion_date >= start_date)
);

CREATE INDEX company_project_active_name_idx ON company_project (name) WHERE archived_at IS NULL;
CREATE INDEX company_project_client_idx ON company_project (client_id);
CREATE INDEX company_project_responsible_staff_idx ON company_project (responsible_staff_id);
CREATE INDEX company_project_status_idx ON company_project (status) WHERE archived_at IS NULL;
