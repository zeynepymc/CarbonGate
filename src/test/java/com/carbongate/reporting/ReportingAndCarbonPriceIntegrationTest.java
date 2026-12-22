package com.carbongate.reporting;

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

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.xpath;

@SpringBootTest
@AutoConfigureMockMvc
class ReportingAndCarbonPriceIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @Test
    void carbonPricesDeclarationJsonXmlAndSavingsStatisticsWorkEndToEnd() throws Exception {
        String producer = UUID.randomUUID().toString();
        String verifier = UUID.randomUUID().toString();
        String outsider = UUID.randomUUID().toString();

        // Setup installation & EAF process
        String plantId = readField(mvc.perform(post("/api/installations")
                        .header(HeaderTenantContext.HEADER, producer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Eregli EAF Plant", "countryCode": "TR"}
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

        // Batch 1: 1000 t rebar (72142000), calculated & VERIFIED
        String batch1 = readField(mvc.perform(post("/api/production-batches")
                        .header(HeaderTenantContext.HEADER, producer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "installationId": "%s",
                                  "processId": "%s",
                                  "cnCode": "72142000",
                                  "batchReference": "REP-2026-001",
                                  "quantityTonnes": 1000.000,
                                  "periodStart": "2026-01-01",
                                  "periodEnd": "2026-01-31"
                                }
                                """.formatted(plantId, processId)))
                .andExpect(status().isCreated())
                .andReturn(), "id");

        String calc1 = readField(mvc.perform(post("/api/production-batches/{id}/calculations", batch1)
                        .header(HeaderTenantContext.HEADER, producer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sourceStreams": [
                                    {"type": "COMBUSTION", "name": "Natural gas", "activityData": 100, "netCalorificValue": 48, "emissionFactor": 0.0561},
                                    {"type": "MASS_BALANCE", "name": "Graphite electrodes", "activityData": 2, "carbonContent": 0.98, "direction": "INPUT"},
                                    {"type": "PROCESS", "name": "Limestone", "activityData": 20, "emissionFactor": 0.44}
                                  ],
                                  "electricity": {"consumedMwh": 450, "emissionFactor": 0.45},
                                  "precursors": [{"name": "Pig iron", "quantityTonnes": 100, "specificDirect": 1.9, "specificIndirect": 0.1}],
                                  "certificatePriceEur": 80.00
                                }
                                """))
                .andExpect(status().isAccepted())
                .andReturn(), "calculationId");

        String verif1 = readField(mvc.perform(post("/api/verifications")
                        .header(HeaderTenantContext.HEADER, producer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"calculationId": "%s", "verifierCompanyId": "%s"}
                                """.formatted(calc1, verifier)))
                .andExpect(status().isCreated())
                .andReturn(), "id");

        mvc.perform(put("/api/verifications/{id}", verif1)
                        .header(HeaderTenantContext.HEADER, verifier)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"decision": "APPROVE", "verifierName": "Dr. Ayse Demir", "accreditationId": "TR-CBAM-042"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        // Batch 2: 500 t wire rod (72131000), calculated only (NOT verified)
        String batch2 = readField(mvc.perform(post("/api/production-batches")
                        .header(HeaderTenantContext.HEADER, producer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "installationId": "%s",
                                  "processId": "%s",
                                  "cnCode": "72131000",
                                  "batchReference": "REP-2026-002",
                                  "quantityTonnes": 500.000,
                                  "periodStart": "2026-02-01",
                                  "periodEnd": "2026-02-28"
                                }
                                """.formatted(plantId, processId)))
                .andExpect(status().isCreated())
                .andReturn(), "id");

        mvc.perform(post("/api/production-batches/{id}/calculations", batch2)
                        .header(HeaderTenantContext.HEADER, producer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "sourceStreams": [
                                    {"type": "COMBUSTION", "name": "Natural gas", "activityData": 50, "netCalorificValue": 48, "emissionFactor": 0.0561}
                                  ],
                                  "certificatePriceEur": 80.00
                                }
                                """))
                .andExpect(status().isAccepted());

        // Carbon price paid in Türkiye (TR-ETS): 400 × 25 - 2000 = 8000 EUR
        mvc.perform(post("/api/installations/{id}/carbon-prices", plantId)
                        .header(HeaderTenantContext.HEADER, producer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "instrumentName": "TR-ETS Pilot",
                                  "reportingYear": 2026,
                                  "coveredEmissionsTco2e": 400.000,
                                  "pricePerTco2eEur": 25.00,
                                  "rebateEur": 2000.00,
                                  "evidenceReference": "TR-ETS-2026-INV-17"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.effectiveAmountPaidEur").value(8000.0))
                .andExpect(jsonPath("$.countryCode").value("TR"));

        // Rebate > gross -> 400
        mvc.perform(post("/api/installations/{id}/carbon-prices", plantId)
                        .header(HeaderTenantContext.HEADER, producer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "instrumentName": "Invalid Rebate",
                                  "reportingYear": 2026,
                                  "coveredEmissionsTco2e": 10.000,
                                  "pricePerTco2eEur": 10.00,
                                  "rebateEur": 500.00
                                }
                                """))
                .andExpect(status().isBadRequest());

        // List carbon prices & cross-tenant 404
        mvc.perform(get("/api/installations/{id}/carbon-prices", plantId)
                        .param("year", "2026")
                        .header(HeaderTenantContext.HEADER, producer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(get("/api/installations/{id}/carbon-prices", plantId)
                        .header(HeaderTenantContext.HEADER, outsider))
                .andExpect(status().isNotFound());

        // Annual CBAM declaration (JSON): only verified snapshot (Batch 1) included
        mvc.perform(get("/api/reports/cbam-declaration")
                        .param("year", "2026")
                        .param("certificatePriceEur", "80")
                        .header(HeaderTenantContext.HEADER, producer))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.verifiedGoodsCount").value(1))
                .andExpect(jsonPath("$.totalQuantityTonnes").value(1000.0))
                .andExpect(jsonPath("$.totalEmbeddedEmissionsTco2e").value(475.267))
                .andExpect(jsonPath("$.totalCarbonPricePaidEur").value(8000.0))
                .andExpect(jsonPath("$.carbonPriceDeductionTco2e").value(100.0))
                .andExpect(jsonPath("$.netCbamCertificatesRequired").value(375.267))
                .andExpect(jsonPath("$.goodsByCnCode", hasSize(1)));

        // Annual CBAM declaration (XML)
        mvc.perform(get("/api/reports/cbam-declaration")
                        .param("year", "2026")
                        .param("format", "xml")
                        .header(HeaderTenantContext.HEADER, producer))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(xpath("/cbamDeclaration/@year").string("2026"))
                .andExpect(xpath("/cbamDeclaration/verifiedItems/item[1]/cnCode").string("72142000"));

        // Unsupported format -> 400
        mvc.perform(get("/api/reports/cbam-declaration")
                        .param("year", "2026")
                        .param("format", "csv")
                        .header(HeaderTenantContext.HEADER, producer))
                .andExpect(status().isBadRequest());

        // Savings statistics: all batches
        mvc.perform(get("/api/statistics/default-vs-actual-savings")
                        .param("year", "2026")
                        .param("certificatePriceEur", "80")
                        .header(HeaderTenantContext.HEADER, producer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.batchCount").value(2))
                .andExpect(jsonPath("$.verifiedBatchCount").value(1))
                .andExpect(jsonPath("$.byInstallation", hasSize(1)))
                .andExpect(jsonPath("$.byCnCode", hasSize(2)))
                .andExpect(jsonPath("$.totalCarbonPricePaidEur").value(8000.0));

        // Savings statistics: verifiedOnly=true
        mvc.perform(get("/api/statistics/default-vs-actual-savings")
                        .param("year", "2026")
                        .param("verifiedOnly", "true")
                        .param("certificatePriceEur", "80")
                        .header(HeaderTenantContext.HEADER, producer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.batchCount").value(1))
                .andExpect(jsonPath("$.totalCertificatesSaved").value(1174.7))
                .andExpect(jsonPath("$.totalEstimatedSavingEur").value(93976.0));

        // Tenant isolation: outsider sees empty report and empty stats
        mvc.perform(get("/api/reports/cbam-declaration")
                        .param("year", "2026")
                        .header(HeaderTenantContext.HEADER, outsider))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verifiedGoodsCount").value(0));

        mvc.perform(get("/api/statistics/default-vs-actual-savings")
                        .param("year", "2026")
                        .header(HeaderTenantContext.HEADER, outsider))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.batchCount").value(0));
    }

    private String readField(MvcResult result, String field) throws Exception {
        JsonNode root = mapper.readTree(result.getResponse().getContentAsString());
        return root.get(field).asText();
    }
}
