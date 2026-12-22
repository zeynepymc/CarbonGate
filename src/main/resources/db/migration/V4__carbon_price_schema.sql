-- Carbon price paid in country of origin (e.g. TR-ETS) for CBAM certificate deduction.

CREATE TABLE carbon_price_record (
    id                        UUID           PRIMARY KEY,
    company_id                UUID           NOT NULL,
    installation_id           UUID           NOT NULL REFERENCES installation (id),
    instrument_name           VARCHAR(150)   NOT NULL,
    country_code              VARCHAR(2)     NOT NULL,
    reporting_year            INTEGER        NOT NULL,
    covered_emissions_tco2e   NUMERIC(14, 3) NOT NULL,
    price_per_tco2e_eur       NUMERIC(10, 2) NOT NULL,
    rebate_eur                NUMERIC(14, 2) NOT NULL DEFAULT 0,
    effective_amount_paid_eur NUMERIC(14, 2) NOT NULL,
    evidence_reference        VARCHAR(200),
    created_at                TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at                TIMESTAMP WITH TIME ZONE NOT NULL,
    version                   BIGINT         NOT NULL DEFAULT 0,
    CONSTRAINT ck_cp_emissions CHECK (covered_emissions_tco2e > 0),
    CONSTRAINT ck_cp_price CHECK (price_per_tco2e_eur >= 0),
    CONSTRAINT ck_cp_rebate CHECK (rebate_eur >= 0)
);
CREATE INDEX ix_cp_company_year ON carbon_price_record (company_id, reporting_year);
CREATE INDEX ix_cp_installation_year ON carbon_price_record (installation_id, reporting_year);
