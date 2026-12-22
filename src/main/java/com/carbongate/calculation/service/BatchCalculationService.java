package com.carbongate.calculation.service;

import com.carbongate.calculation.api.dto.BatchCalculationRequest;
import com.carbongate.calculation.api.dto.EmbeddedEmissionsResponse;
import com.carbongate.calculation.engine.CalculationInput;
import com.carbongate.calculation.engine.CombustionStream;
import com.carbongate.calculation.engine.DefaultValueComparator;
import com.carbongate.calculation.engine.ElectricityInput;
import com.carbongate.calculation.engine.EmissionCalculator;
import com.carbongate.calculation.engine.EmissionResult;
import com.carbongate.calculation.engine.MassBalanceStream;
import com.carbongate.calculation.engine.PrecursorInput;
import com.carbongate.calculation.engine.ProcessStream;
import com.carbongate.calculation.engine.SourceStream;
import com.carbongate.calculation.persistence.BatchCalculation;
import com.carbongate.calculation.persistence.BatchCalculationRepository;
import com.carbongate.calculation.reference.CbamDefaultLookupService;
import com.carbongate.calculation.reference.DefaultValueView;
import com.carbongate.common.error.BusinessRuleException;
import com.carbongate.common.error.ConflictException;
import com.carbongate.common.error.NotFoundException;
import com.carbongate.common.tenant.TenantContext;
import com.carbongate.registry.domain.ProductionBatch;
import com.carbongate.registry.repository.ProductionBatchRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class BatchCalculationService {

    private static final TypeReference<List<EmissionResult.StreamEmission>> STREAM_LIST_TYPE =
            new TypeReference<>() {};

    private final TenantContext tenant;
    private final ProductionBatchRepository batches;
    private final BatchCalculationRepository calculations;
    private final CbamDefaultLookupService defaultLookup;
    private final ObjectMapper mapper;

    private final EmissionCalculator calculator = new EmissionCalculator();
    private final DefaultValueComparator comparator = new DefaultValueComparator();

    public BatchCalculationService(TenantContext tenant,
                                   ProductionBatchRepository batches,
                                   BatchCalculationRepository calculations,
                                   CbamDefaultLookupService defaultLookup,
                                   ObjectMapper mapper) {
        this.tenant = tenant;
        this.batches = batches;
        this.calculations = calculations;
        this.defaultLookup = defaultLookup;
        this.mapper = mapper;
    }

    public EmbeddedEmissionsResponse calculate(UUID batchId, BatchCalculationRequest req) {
        UUID companyId = tenant.currentCompanyId();
        ProductionBatch batch = batches.findByIdAndCompanyId(batchId, companyId)
                .orElseThrow(() -> new NotFoundException("ProductionBatch", batchId));
        if (batch.getStatus().isLocked()) {
            throw new ConflictException("Cannot recalculate a batch while " + batch.getStatus());
        }

        CalculationInput input = toEngineInput(batch, req);
        EmissionResult result = calculator.calculate(input);

        DefaultValueView defaultValue = lookupDefaultOrNull(batch);
        DefaultValueComparator.SavingsResult savings = defaultValue == null
                ? null
                : comparator.compare(
                        result.specificCbamRelevant(),
                        defaultValue.cbamRelevantSee(),
                        defaultValue.markupRate(),
                        batch.getQuantityTonnes(),
                        req.certificatePriceEur());

        int nextVersion = calculations.findTopByBatchIdOrderByVersionNumberDesc(batchId)
                .map(c -> c.getVersionNumber() + 1)
                .orElse(1);

        String streamsJson = mapper.writeValueAsString(result.streams());
        BatchCalculation saved = calculations.save(BatchCalculation.record(
                companyId, batch, nextVersion, result, defaultValue, savings,
                req.certificatePriceEur(), streamsJson));
        batch.markCalculated();
        batches.save(batch);

        return EmbeddedEmissionsResponse.from(saved, result.streams());
    }

    @Transactional(readOnly = true)
    public EmbeddedEmissionsResponse getLatestForBatch(UUID batchId) {
        UUID companyId = tenant.currentCompanyId();
        batches.findByIdAndCompanyId(batchId, companyId)
                .orElseThrow(() -> new NotFoundException("ProductionBatch", batchId));
        BatchCalculation latest = calculations.findTopByBatchIdOrderByVersionNumberDesc(batchId)
                .orElseThrow(() -> new NotFoundException("BatchCalculation", batchId));
        List<EmissionResult.StreamEmission> streams = mapper.readValue(latest.getStreamsJson(), STREAM_LIST_TYPE);
        return EmbeddedEmissionsResponse.from(latest, streams);
    }

    private DefaultValueView lookupDefaultOrNull(ProductionBatch batch) {
        try {
            return defaultLookup.lookup(
                    batch.getProduct().getCnCode(),
                    batch.getInstallation().getCountryCode(),
                    batch.getPeriodEnd().getYear());
        } catch (NotFoundException e) {
            return null;
        }
    }

    private static CalculationInput toEngineInput(ProductionBatch batch, BatchCalculationRequest req) {
        List<SourceStream> streams = req.sourceStreams() == null
                ? List.of()
                : req.sourceStreams().stream().map(BatchCalculationService::mapStream).toList();

        ElectricityInput electricity = req.electricity() == null
                ? ElectricityInput.NONE
                : new ElectricityInput(req.electricity().consumedMwh(), req.electricity().emissionFactor());

        List<PrecursorInput> precursors = req.precursors() == null
                ? List.of()
                : req.precursors().stream()
                        .map(p -> new PrecursorInput(
                                p.name().trim(), p.quantityTonnes(), p.specificDirect(), p.specificIndirect()))
                        .toList();

        return new CalculationInput(
                batch.getProduct().getCategory(),
                batch.getQuantityTonnes(),
                streams,
                electricity,
                precursors);
    }

    private static SourceStream mapStream(BatchCalculationRequest.StreamInputDto dto) {
        String type = dto.type().trim().toUpperCase(Locale.ROOT);
        String name = dto.name().trim();
        return switch (type) {
            case "COMBUSTION" -> new CombustionStream(
                    name,
                    dto.activityData(),
                    require(dto.netCalorificValue(), "netCalorificValue", type),
                    require(dto.emissionFactor(), "emissionFactor", type),
                    dto.oxidationFactor() == null ? BigDecimal.ONE : dto.oxidationFactor(),
                    dto.biomassFraction() == null ? BigDecimal.ZERO : dto.biomassFraction());
            case "PROCESS" -> new ProcessStream(
                    name,
                    dto.activityData(),
                    require(dto.emissionFactor(), "emissionFactor", type),
                    dto.conversionFactor() == null ? BigDecimal.ONE : dto.conversionFactor());
            case "MASS_BALANCE" -> new MassBalanceStream(
                    name,
                    dto.activityData(),
                    require(dto.carbonContent(), "carbonContent", type),
                    parseDirection(dto.direction()));
            default -> throw new BusinessRuleException("Unsupported source stream type: " + dto.type());
        };
    }

    private static BigDecimal require(BigDecimal value, String field, String type) {
        if (value == null) {
            throw new BusinessRuleException(field + " is required for " + type + " streams");
        }
        return value;
    }

    private static MassBalanceStream.Direction parseDirection(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new BusinessRuleException("direction is required for MASS_BALANCE streams");
        }
        try {
            return MassBalanceStream.Direction.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException("Invalid mass-balance direction: " + raw);
        }
    }
}
