-- CarbonGate calculation persistence, verification workflow and immutable snapshots.

CREATE TABLE batch_calculation (
    id                         UUID           PRIMARY KEY,
    company_id                 UUID           NOT NULL,
    batch_id                   UUID           NOT NULL REFERENCES production_batch (id),
    version_number             INTEGER        NOT NULL,
    direct_emissions           NUMERIC(14, 3) NOT NULL,
    indirect_emissions         NUMERIC(14, 3) NOT NULL,
    precursor_direct_emissions NUMERIC(14, 3) NOT NULL,
    precursor_indirect_emissions NUMERIC(14, 3) NOT NULL,
    specific_direct            NUMERIC(10, 4) NOT NULL,
    specific_indirect          NUMERIC(10, 4) NOT NULL,
    specific_total             NUMERIC(10, 4) NOT NULL,
    specific_cbam_relevant     NUMERIC(10, 4) NOT NULL,
    embedded_cbam_relevant     NUMERIC(14, 3) NOT NULL,
    default_direct_see         NUMERIC(10, 4),
    default_indirect_see       NUMERIC(10, 4),
    default_cbam_relevant_see  NUMERIC(10, 4),
    markup_rate                NUMERIC(5, 4),
    marked_up_default_see      NUMERIC(10, 4),
    certificates_saved         NUMERIC(14, 3),
    saved_percent              NUMERIC(6, 2),
    certificate_price_eur      NUMERIC(10, 2),
    estimated_saving_eur       NUMERIC(14, 2),
    recommended_basis          VARCHAR(20),
    default_table_version      VARCHAR(40),
    streams_json               VARCHAR(8000)  NOT NULL,
    calculated_at              TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at                 TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at                 TIMESTAMP WITH TIME ZONE NOT NULL,
    version                    BIGINT         NOT NULL DEFAULT 0,
    CONSTRAINT uq_batch_calc_version UNIQUE (batch_id, version_number)
);
CREATE INDEX ix_batch_calc_company ON batch_calculation (company_id);

CREATE TABLE verification_request (
    id                  UUID          PRIMARY KEY,
    calculation_id      UUID          NOT NULL REFERENCES batch_calculation (id),
    producer_company_id UUID          NOT NULL,
    verifier_company_id UUID,
    status              VARCHAR(20)   NOT NULL,
    producer_notes      VARCHAR(1000),
    verifier_comment    VARCHAR(1000),
    verifier_name       VARCHAR(200),
    accreditation_id    VARCHAR(100),
    requested_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    decided_at          TIMESTAMP WITH TIME ZONE,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL,
    version             BIGINT        NOT NULL DEFAULT 0
);
CREATE INDEX ix_verif_calc ON verification_request (calculation_id);
CREATE INDEX ix_verif_producer ON verification_request (producer_company_id);

-- Append-only record locked upon verifier approval; carries a SHA-256 integrity hash.
CREATE TABLE emission_snapshot (
    id                     UUID           PRIMARY KEY,
    verification_id        UUID           NOT NULL UNIQUE REFERENCES verification_request (id),
    calculation_id         UUID           NOT NULL UNIQUE REFERENCES batch_calculation (id),
    batch_id               UUID           NOT NULL REFERENCES production_batch (id),
    producer_company_id    UUID           NOT NULL,
    verifier_company_id    UUID           NOT NULL,
    installation_id        UUID           NOT NULL REFERENCES installation (id),
    cn_code                VARCHAR(8)     NOT NULL,
    product_category       VARCHAR(30)    NOT NULL,
    quantity_tonnes        NUMERIC(14, 3) NOT NULL,
    period_start           DATE           NOT NULL,
    period_end             DATE           NOT NULL,
    specific_direct        NUMERIC(10, 4) NOT NULL,
    specific_indirect      NUMERIC(10, 4) NOT NULL,
    specific_cbam_relevant NUMERIC(10, 4) NOT NULL,
    embedded_cbam_relevant NUMERIC(14, 3) NOT NULL,
    marked_up_default_see  NUMERIC(10, 4),
    certificates_saved     NUMERIC(14, 3),
    default_table_version  VARCHAR(40),
    verifier_name          VARCHAR(200)   NOT NULL,
    accreditation_id       VARCHAR(100),
    content_hash           VARCHAR(64)    NOT NULL,
    locked_at              TIMESTAMP WITH TIME ZONE NOT NULL
);
CREATE INDEX ix_snapshot_batch ON emission_snapshot (batch_id);
CREATE INDEX ix_snapshot_producer ON emission_snapshot (producer_company_id);
