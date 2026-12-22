package com.carbongate.registry;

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
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RegistryFlowIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @Test
    void productCatalogIsPublicAndListsSevenSeededCnCodes() throws Exception {
        mvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(7)));
    }

    @Test
    void missingCompanyHeaderIsRejectedWith401() throws Exception {
        mvc.perform(get("/api/installations"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void fullProducerFlowIsolatesTenantsAndValidatesBusinessRules() throws Exception {
        String tenantA = UUID.randomUUID().toString();
        String tenantB = UUID.randomUUID().toString();

        // Invalid installation payload -> 400 with field errors
        mvc.perform(post("/api/installations")
                        .header(HeaderTenantContext.HEADER, tenantA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": " ", "countryCode": "TUR"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.countryCode").exists());

        // Create installation for tenant A
        MvcResult createPlantRes = mvc.perform(post("/api/installations")
                        .header(HeaderTenantContext.HEADER, tenantA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Marmara EAF Steel Mill",
                                  "countryCode": "tr",
                                  "city": "Kocaeli",
                                  "unlocode": "trkoc",
                                  "mainActivity": "Electric arc furnace steelmaking",
                                  "capacityTonnesPerYear": 500000.000
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/api/installations/")))
                .andExpect(jsonPath("$.countryCode").value("TR"))
                .andExpect(jsonPath("$.unlocode").value("TRKOC"))
                .andReturn();
        String plantId = readId(createPlantRes);

        // List installations
        mvc.perform(get("/api/installations")
                        .header(HeaderTenantContext.HEADER, tenantA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.id=='" + plantId + "')]").exists());

        // Update installation
        mvc.perform(put("/api/installations/{id}", plantId)
                        .header(HeaderTenantContext.HEADER, tenantA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Marmara EAF Steel Plant",
                                  "countryCode": "TR",
                                  "city": "Gebze",
                                  "capacityTonnesPerYear": 600000.000
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Marmara EAF Steel Plant"))
                .andExpect(jsonPath("$.city").value("Gebze"));

        // Add EAF process
        MvcResult createProcRes = mvc.perform(post("/api/installations/{id}/processes", plantId)
                        .header(HeaderTenantContext.HEADER, tenantA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "EAF Furnace #1", "route": "EAF"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.category").value("IRON_AND_STEEL"))
                .andReturn();
        String processId = readId(createProcRes);

        // Detail includes process
        mvc.perform(get("/api/installations/{id}", plantId)
                        .header(HeaderTenantContext.HEADER, tenantA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.processes", hasSize(1)))
                .andExpect(jsonPath("$.processes[0].id").value(processId));

        // Create valid steel batch
        String batchBody = """
                {
                  "installationId": "%s",
                  "processId": "%s",
                  "cnCode": "72142000",
                  "batchReference": "BATCH-2026-001",
                  "quantityTonnes": 1000.000,
                  "periodStart": "2026-01-01",
                  "periodEnd": "2026-01-31"
                }
                """.formatted(plantId, processId);

        MvcResult createBatchRes = mvc.perform(post("/api/production-batches")
                        .header(HeaderTenantContext.HEADER, tenantA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(batchBody))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", startsWith("/api/production-batches/")))
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.category").value("IRON_AND_STEEL"))
                .andReturn();
        String batchId = readId(createBatchRes);

        // Get & list batches
        mvc.perform(get("/api/production-batches/{id}", batchId)
                        .header(HeaderTenantContext.HEADER, tenantA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.batchReference").value("BATCH-2026-001"));

        mvc.perform(get("/api/production-batches")
                        .header(HeaderTenantContext.HEADER, tenantA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.id=='" + batchId + "')]").exists());

        // Duplicate batch reference -> 409
        mvc.perform(post("/api/production-batches")
                        .header(HeaderTenantContext.HEADER, tenantA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(batchBody))
                .andExpect(status().isConflict());

        // Category mismatch (aluminium CN on steel process) -> 400
        mvc.perform(post("/api/production-batches")
                        .header(HeaderTenantContext.HEADER, tenantA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "installationId": "%s",
                                  "processId": "%s",
                                  "cnCode": "76011000",
                                  "quantityTonnes": 100.000,
                                  "periodStart": "2026-01-01",
                                  "periodEnd": "2026-01-31"
                                }
                                """.formatted(plantId, processId)))
                .andExpect(status().isBadRequest());

        // periodEnd before periodStart -> 400
        mvc.perform(post("/api/production-batches")
                        .header(HeaderTenantContext.HEADER, tenantA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "installationId": "%s",
                                  "processId": "%s",
                                  "cnCode": "72142000",
                                  "quantityTonnes": 100.000,
                                  "periodStart": "2026-02-01",
                                  "periodEnd": "2026-01-31"
                                }
                                """.formatted(plantId, processId)))
                .andExpect(status().isBadRequest());

        // Cross-tenant isolation: tenant B gets 404 on all tenant A resources
        mvc.perform(get("/api/installations/{id}", plantId)
                        .header(HeaderTenantContext.HEADER, tenantB))
                .andExpect(status().isNotFound());

        mvc.perform(put("/api/installations/{id}", plantId)
                        .header(HeaderTenantContext.HEADER, tenantB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Hijack", "countryCode": "TR"}
                                """))
                .andExpect(status().isNotFound());

        mvc.perform(post("/api/installations/{id}/processes", plantId)
                        .header(HeaderTenantContext.HEADER, tenantB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Unauthorized", "route": "EAF"}
                                """))
                .andExpect(status().isNotFound());

        mvc.perform(get("/api/production-batches/{id}", batchId)
                        .header(HeaderTenantContext.HEADER, tenantB))
                .andExpect(status().isNotFound());
    }

    private String readId(MvcResult result) throws Exception {
        JsonNode root = mapper.readTree(result.getResponse().getContentAsString());
        return root.get("id").asText();
    }
}
