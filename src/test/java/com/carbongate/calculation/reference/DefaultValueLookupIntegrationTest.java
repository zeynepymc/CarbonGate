package com.carbongate.calculation.reference;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DefaultValueLookupIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void steelRebarExcludesIndirectAndAppliesAnnualMarkups() throws Exception {
        mvc.perform(get("/api/default-values")
                        .param("cnCode", "72142000")
                        .param("country", "tr")
                        .param("year", "2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.countryCode").value("TR"))
                .andExpect(jsonPath("$.cbamRelevantSee").value(1.5))
                .andExpect(jsonPath("$.markupRate").value(0.1))
                .andExpect(jsonPath("$.markedUpCbamRelevantSee").value(1.65));

        mvc.perform(get("/api/default-values")
                        .param("cnCode", "72142000")
                        .param("country", "TR")
                        .param("year", "2027"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.markupRate").value(0.2))
                .andExpect(jsonPath("$.markedUpCbamRelevantSee").value(1.8));

        mvc.perform(get("/api/default-values")
                        .param("cnCode", "72142000")
                        .param("country", "TR")
                        .param("year", "2028"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.markupRate").value(0.3))
                .andExpect(jsonPath("$.markedUpCbamRelevantSee").value(1.95));
    }

    @Test
    void cementIncludesIndirectEmissionsInCbamRelevantValue() throws Exception {
        mvc.perform(get("/api/default-values")
                        .param("cnCode", "25232900")
                        .param("country", "TR")
                        .param("year", "2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cbamRelevantSee").value(0.81))
                .andExpect(jsonPath("$.markedUpCbamRelevantSee").value(0.891));
    }

    @Test
    void unknownCnCodeReturns404() throws Exception {
        mvc.perform(get("/api/default-values")
                        .param("cnCode", "99999999")
                        .param("country", "TR")
                        .param("year", "2026"))
                .andExpect(status().isNotFound());
    }
}
