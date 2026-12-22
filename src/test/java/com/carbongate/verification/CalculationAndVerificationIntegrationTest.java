package com.carbongate.verification;

import com.carbongate.common.tenant.HeaderTenantContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static org.hamcrest.Matchers.hasLength;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CalculationAndVerificationIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @Test
    void fullCalculationVerificationRejectionResubmissionAndImmutabilityFlow() throws Exception {
        String producer = UUID.randomUUID().toString();
        String verifier = UUID.randomUUID().toString();
        String outsider = UUID.randomUUID().toString();

        // 1. Register installation, EAF process and 1000 t rebar batch (CN 72142000)
        String plantId = readField(mvc.perform(post("/api/installations")
                        .header(HeaderTenantContext.HEADER, producer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Iskenderun EAF Steel", "countryCode": "TR"}
                                """))
                .andExpect(status().isCreated())
                .andReturn(), "id");

        String processId = readField(mvc.perform(post("/api/installations/{id}/processes", plantId)
                        .header(HeaderTenantContext.HEADER, producer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "EAF #1", "route": "EAF"}
                                """))
                .andExpect(status().isCreated())
                .andReturn(), "id");

        String batchId = readField(mvc.perform(post("/api/production-batches")
                        .header(HeaderTenantContext.HEADER, producer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "installationId": "%s",
                                  "processId": "%s",
                                  "cnCode": "72142000",
                                  "batchReference": "VERIF-EAF-001",
                                  "quantityTonnes": 1000.000,
                                  "periodStart": "2026-01-01",
                                  "periodEnd": "2026-01-31"
                                }
                                """.formatted(plantId, processId)))
                .andExpect(status().isCreated())
                .andReturn(), "id");

        // 2. Run reference EAF calculation (direct=475.267, indirect=212.500 -> SEE_dir=0.4753)
        String calcPayload = """
                {
                  "sourceStreams": [
                    {
                      "type": "COMBUSTION",
                      "name": "Natural gas",
                      "activityData": 100,
                      "netCalorificValue": 48,
                      "emissionFactor": 0.0561
                    },
                    {
                      "type": "MASS_BALANCE",
                      "name": "Graphite electrodes",
                      "activityData": 2,
                      "carbonContent": 0.98,
                      "direction": "INPUT"
                    },
                    {
                      "type": "PROCESS",
                      "name": "Limestone",
                      "activityData": 20,
                      "emissionFactor": 0.44
                    }
                  ],
                  "electricity": {
                    "consumedMwh": 450,
                    "emissionFactor": 0.45
                  },
                  "precursors": [
                    {
                      "name": "Pig iron",
                      "quantityTonnes": 100,
                      "specificDirect": 1.9,
                      "specificIndirect": 0.1
                    }
                  ],
                  "certificatePriceEur": 80.00
                }
                """;

        MvcResult calcRes = mvc.perform(post("/api/production-batches/{id}/calculations", batchId)
                        .header(HeaderTenantContext.HEADER, producer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(calcPayload))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.versionNumber").value(1))
                .andExpect(jsonPath("$.batchStatus").value("CALCULATED"))
                .andExpect(jsonPath("$.specificDirect").value(0.4753))
                .andExpect(jsonPath("$.specificIndirect").value(0.2125))
                .andExpect(jsonPath("$.specificCbamRelevant").value(0.4753))
                .andExpect(jsonPath("$.streams", hasSize(3)))
                .andExpect(jsonPath("$.defaultComparison.markedUpDefaultSee").value(1.65))
                .andExpect(jsonPath("$.defaultComparison.certificatesSaved").value(1174.7))
                .andExpect(jsonPath("$.defaultComparison.estimatedSavingEur").value(93976.0))
                .andExpect(jsonPath("$.defaultComparison.recommendedBasis").value("ACTUAL"))
                .andReturn();
        String calcIdV1 = readField(calcRes, "calculationId");

        // 3. Persisted embedded-emissions endpoint returns same calculation
        mvc.perform(get("/api/production-batches/{id}/embedded-emissions", batchId)
                        .header(HeaderTenantContext.HEADER, producer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.calculationId").value(calcIdV1))
                .andExpect(jsonPath("$.streams", hasSize(3)));

        // 4. Installation summary reflects weighted emission intensity
        mvc.perform(get("/api/installations/{id}", plantId)
                        .header(HeaderTenantContext.HEADER, producer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.emissionIntensityTco2ePerTonne").value(0.4753));

        // 5. Submit verification v1 -> batch locked (UNDER_VERIFICATION)
        String verifV1 = readField(mvc.perform(post("/api/verifications")
                        .header(HeaderTenantContext.HEADER, producer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "calculationId": "%s",
                                  "verifierCompanyId": "%s",
                                  "notes": "Q1 EAF batch ready for audit"
                                }
                                """.formatted(calcIdV1, verifier)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn(), "id");

        // Locked batch rejects edits and recalculations with 409
        mvc.perform(put("/api/production-batches/{id}", batchId)
                        .header(HeaderTenantContext.HEADER, producer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "batchReference": "VERIF-EAF-001",
                                  "quantityTonnes": 950.000,
                                  "periodStart": "2026-01-01",
                                  "periodEnd": "2026-01-31"
                                }
                                """))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/production-batches/{id}/calculations", batchId)
                        .header(HeaderTenantContext.HEADER, producer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(calcPayload))
                .andExpect(status().isConflict());

        // Self-verification rejected with 400
        mvc.perform(put("/api/verifications/{id}", verifV1)
                        .header(HeaderTenantContext.HEADER, producer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "decision": "APPROVE",
                                  "verifierName": "Self Auditor"
                                }
                                """))
                .andExpect(status().isBadRequest());

        // Outsider gets 404 on both embedded-emissions and verification
        mvc.perform(get("/api/production-batches/{id}/embedded-emissions", batchId)
                        .header(HeaderTenantContext.HEADER, outsider))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/verifications/{id}", verifV1)
                        .header(HeaderTenantContext.HEADER, outsider))
                .andExpect(status().isNotFound());
        mvc.perform(put("/api/verifications/{id}", verifV1)
                        .header(HeaderTenantContext.HEADER, outsider)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "decision": "APPROVE",
                                  "verifierName": "Unauthorized"
                                }
                                """))
                .andExpect(status().isNotFound());

        // Rejection without comment -> 400
        mvc.perform(put("/api/verifications/{id}", verifV1)
                        .header(HeaderTenantContext.HEADER, verifier)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "decision": "REJECT",
                                  "verifierName": "Dr. Ayse Demir"
                                }
                                """))
                .andExpect(status().isBadRequest());

        // Verifier rejects with reason -> batch unlocks back to CALCULATED
        mvc.perform(put("/api/verifications/{id}", verifV1)
                        .header(HeaderTenantContext.HEADER, verifier)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "decision": "REJECT",
                                  "comment": "Please double-check limestone meter calibration",
                                  "verifierName": "Dr. Ayse Demir",
                                  "accreditationId": "TR-CBAM-042"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.snapshotId").isEmpty());

        // 6. Producer recalculates v2, submits new verification, verifier approves
        String calcIdV2 = readField(mvc.perform(post("/api/production-batches/{id}/calculations", batchId)
                        .header(HeaderTenantContext.HEADER, producer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(calcPayload))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.versionNumber").value(2))
                .andReturn(), "calculationId");

        String verifV2 = readField(mvc.perform(post("/api/verifications")
                        .header(HeaderTenantContext.HEADER, producer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "calculationId": "%s",
                                  "verifierCompanyId": "%s"
                                }
                                """.formatted(calcIdV2, verifier)))
                .andExpect(status().isCreated())
                .andReturn(), "id");

        mvc.perform(put("/api/verifications/{id}", verifV2)
                        .header(HeaderTenantContext.HEADER, verifier)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "decision": "APPROVE",
                                  "comment": "Evidence verified on site",
                                  "verifierName": "Dr. Ayse Demir",
                                  "accreditationId": "TR-CBAM-042"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.snapshotId").isNotEmpty())
                .andExpect(jsonPath("$.snapshotContentHash", hasLength(64)));

        // 7. Immutability after approval: re-decision, batch edit, recalculation all -> 409
        mvc.perform(put("/api/verifications/{id}", verifV2)
                        .header(HeaderTenantContext.HEADER, verifier)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "decision": "REJECT",
                                  "comment": "Changed mind",
                                  "verifierName": "Dr. Ayse Demir"
                                }
                                """))
                .andExpect(status().isConflict());

        mvc.perform(put("/api/production-batches/{id}", batchId)
                        .header(HeaderTenantContext.HEADER, producer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "batchReference": "VERIF-EAF-001",
                                  "quantityTonnes": 900.000,
                                  "periodStart": "2026-01-01",
                                  "periodEnd": "2026-01-31"
                                }
                                """))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/production-batches/{id}/calculations", batchId)
                        .header(HeaderTenantContext.HEADER, producer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(calcPayload))
                .andExpect(status().isConflict());

        // Batch is now permanently VERIFIED
        mvc.perform(get("/api/production-batches/{id}", batchId)
                        .header(HeaderTenantContext.HEADER, producer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("VERIFIED"));
    }

    private String readField(MvcResult result, String field) throws Exception {
        JsonNode root = mapper.readTree(result.getResponse().getContentAsString());
        return root.get(field).asText();
    }
}
