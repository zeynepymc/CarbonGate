package com.carbongate.reporting.carbonprice;

import com.carbongate.common.error.BusinessRuleException;
import com.carbongate.common.persistence.AuditableEntity;
import com.carbongate.registry.domain.Installation;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

/** Effective carbon price paid in the country of origin (e.g. TR-ETS), deductible from CBAM. */
@Entity
@Table(name = "carbon_price_record")
public class CarbonPriceRecord extends AuditableEntity {

    @Column(name = "company_id", nullable = false, updatable = false)
    private UUID companyId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "installation_id", nullable = false, updatable = false)
    private Installation installation;

    @Column(name = "instrument_name", nullable = false, length = 150)
    private String instrumentName;

    @Column(name = "country_code", nullable = false, length = 2)
    private String countryCode;

    @Column(name = "reporting_year", nullable = false)
    private int reportingYear;

    @Column(name = "covered_emissions_tco2e", nullable = false, precision = 14, scale = 3)
    private BigDecimal coveredEmissionsTco2e;

    @Column(name = "price_per_tco2e_eur", nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerTco2eEur;

    @Column(name = "rebate_eur", nullable = false, precision = 14, scale = 2)
    private BigDecimal rebateEur;

    @Column(name = "effective_amount_paid_eur", nullable = false, precision = 14, scale = 2)
    private BigDecimal effectiveAmountPaidEur;

    @Column(name = "evidence_reference", length = 200)
    private String evidenceReference;

    protected CarbonPriceRecord() {
    }

    public static CarbonPriceRecord create(UUID companyId,
                                           Installation installation,
                                           String instrumentName,
                                           int reportingYear,
                                           BigDecimal coveredEmissionsTco2e,
                                           BigDecimal pricePerTco2eEur,
                                           BigDecimal rebateEur,
                                           String evidenceReference) {
        BigDecimal rebate = rebateEur == null ? BigDecimal.ZERO : rebateEur;
        BigDecimal gross = coveredEmissionsTco2e.multiply(pricePerTco2eEur);
        BigDecimal net = gross.subtract(rebate);
        if (net.signum() < 0) {
            throw new BusinessRuleException("Rebate cannot exceed gross carbon price paid");
        }

        CarbonPriceRecord record = new CarbonPriceRecord();
        record.companyId = companyId;
        record.installation = installation;
        record.instrumentName = instrumentName;
        record.countryCode = installation.getCountryCode();
        record.reportingYear = reportingYear;
        record.coveredEmissionsTco2e = coveredEmissionsTco2e.setScale(3, RoundingMode.HALF_UP);
        record.pricePerTco2eEur = pricePerTco2eEur.setScale(2, RoundingMode.HALF_UP);
        record.rebateEur = rebate.setScale(2, RoundingMode.HALF_UP);
        record.effectiveAmountPaidEur = net.setScale(2, RoundingMode.HALF_UP);
        record.evidenceReference = evidenceReference;
        return record;
    }

    public UUID getCompanyId() { return companyId; }
    public Installation getInstallation() { return installation; }
    public String getInstrumentName() { return instrumentName; }
    public String getCountryCode() { return countryCode; }
    public int getReportingYear() { return reportingYear; }
    public BigDecimal getCoveredEmissionsTco2e() { return coveredEmissionsTco2e; }
    public BigDecimal getPricePerTco2eEur() { return pricePerTco2eEur; }
    public BigDecimal getRebateEur() { return rebateEur; }
    public BigDecimal getEffectiveAmountPaidEur() { return effectiveAmountPaidEur; }
    public String getEvidenceReference() { return evidenceReference; }
}
