package br.com.fiap.triagem.adapter.in.rest;

import br.com.fiap.triagem.domain.model.EncounterStatus;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:triagem;MODE=MSSQLServer;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
@AutoConfigureMockMvc
@Transactional
class EncounterApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void registersEncounterReviewsPriorityRecordsAuditAndAdvancesStatus() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/v1/encounters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "patientReference": "demo-001",
                                  "chiefComplaint": "Queixa fictícia",
                                  "assessmentSignals": ["PRIORITY_REVIEW"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.suggestedPriority").value("P2"))
                .andExpect(jsonPath("$.priority").value("P2"))
                .andExpect(jsonPath("$.status").value("WAITING"))
                .andReturn();

        JsonNode encounter = objectMapper.readTree(created.getResponse().getContentAsString());
        String id = encounter.get("id").asText();

        MvcResult lowerPriorityCreated = mockMvc.perform(post("/api/v1/encounters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "patientReference": "demo-003",
                                  "chiefComplaint": "Outra queixa fictícia",
                                  "assessmentSignals": []
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.priority").value("P3"))
                .andReturn();
        String lowerPriorityId = objectMapper.readTree(lowerPriorityCreated.getResponse().getContentAsString())
                .get("id").asText();

        mockMvc.perform(get("/api/v1/encounters/queue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[1].id").value(lowerPriorityId));

        mockMvc.perform(put("/api/v1/encounters/{id}/priority", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "priority": "P1",
                                  "reviewerReference": "profissional-demo",
                                  "reason": "Revisão fictícia"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.suggestedPriority").value("P2"))
                .andExpect(jsonPath("$.priority").value("P1"));

        mockMvc.perform(get("/api/v1/encounters/{id}/priority-reviews", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].previousPriority").value("P2"))
                .andExpect(jsonPath("$[0].newPriority").value("P1"))
                .andExpect(jsonPath("$[0].reason").value("Revisão fictícia"));

        mockMvc.perform(patch("/api/v1/encounters/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new EncounterController.ChangeStatusRequest(EncounterStatus.IN_SERVICE))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_SERVICE"));

        mockMvc.perform(get("/api/v1/encounters/queue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(lowerPriorityId));
    }

    @Test
    void rejectsInvalidStatusTransitionWithConflict() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/v1/encounters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "patientReference": "demo-002",
                                  "chiefComplaint": "Queixa fictícia",
                                  "assessmentSignals": []
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        String id = objectMapper.readTree(created.getResponse().getContentAsString())
                .get("id").asText();

        mockMvc.perform(patch("/api/v1/encounters/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new EncounterController.ChangeStatusRequest(EncounterStatus.COMPLETED))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void returnsNotFoundForUnknownEncounter() throws Exception {
        mockMvc.perform(get("/api/v1/encounters/00000000-0000-0000-0000-000000000001"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidRegistrationPayload() throws Exception {
        mockMvc.perform(post("/api/v1/encounters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "patientReference": " ",
                                  "chiefComplaint": "Queixa fictícia",
                                  "assessmentSignals": []
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }
}
