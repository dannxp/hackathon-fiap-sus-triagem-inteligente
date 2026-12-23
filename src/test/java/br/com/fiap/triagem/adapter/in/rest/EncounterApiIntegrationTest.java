package br.com.fiap.triagem.adapter.in.rest;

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
        MvcResult created = mockMvc.perform(post("/api/v1/atendimentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "referenciaPaciente": "demo-001",
                                  "queixaPrincipal": "Queixa fictícia",
                                  "sinaisAvaliacao": ["REVISAR_PRIORIDADE"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.prioridadeSugerida").value("P2"))
                .andExpect(jsonPath("$.prioridade").value("P2"))
                .andExpect(jsonPath("$.situacao").value("AGUARDANDO"))
                .andExpect(jsonPath("$.referenciaPaciente").value("demo-001"))
                .andExpect(jsonPath("$.patientReference").doesNotExist())
                .andReturn();

        JsonNode encounter = objectMapper.readTree(created.getResponse().getContentAsString());
        String id = encounter.get("id").asText();

        MvcResult lowerPriorityCreated = mockMvc.perform(post("/api/v1/atendimentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "referenciaPaciente": "demo-003",
                                  "queixaPrincipal": "Outra queixa fictícia",
                                  "sinaisAvaliacao": []
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.prioridade").value("P3"))
                .andReturn();
        String lowerPriorityId = objectMapper.readTree(lowerPriorityCreated.getResponse().getContentAsString())
                .get("id").asText();

        mockMvc.perform(get("/api/v1/atendimentos/fila"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[1].id").value(lowerPriorityId));

        mockMvc.perform(put("/api/v1/atendimentos/{id}/prioridade", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "prioridade": "P1",
                                  "referenciaProfissional": "profissional-demo",
                                  "motivo": "Revisão fictícia"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prioridadeSugerida").value("P2"))
                .andExpect(jsonPath("$.prioridade").value("P1"));

        mockMvc.perform(get("/api/v1/atendimentos/{id}/revisoes-prioridade", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].prioridadeAnterior").value("P2"))
                .andExpect(jsonPath("$[0].novaPrioridade").value("P1"))
                .andExpect(jsonPath("$[0].motivo").value("Revisão fictícia"));

        mockMvc.perform(patch("/api/v1/atendimentos/{id}/situacao", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "situacao": "EM_ATENDIMENTO"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.situacao").value("EM_ATENDIMENTO"));

        mockMvc.perform(get("/api/v1/atendimentos/fila"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(lowerPriorityId));
    }

    @Test
    void rejectsInvalidStatusTransitionWithConflict() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/v1/atendimentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "referenciaPaciente": "demo-002",
                                  "queixaPrincipal": "Queixa fictícia",
                                  "sinaisAvaliacao": []
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        String id = objectMapper.readTree(created.getResponse().getContentAsString())
                .get("id").asText();

        mockMvc.perform(patch("/api/v1/atendimentos/{id}/situacao", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "situacao": "CONCLUIDO"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    @Test
    void summarizesWaitingQueueByCurrentPriorityAndExcludesNonWaitingEncounters() throws Exception {
        MvcResult immediate = mockMvc.perform(post("/api/v1/atendimentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "referenciaPaciente": "demo-imediato",
                                  "queixaPrincipal": "Queixa fictícia",
                                  "sinaisAvaliacao": ["REVISAR_IMEDIATAMENTE"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String immediateId = objectMapper.readTree(immediate.getResponse().getContentAsString())
                .get("id").asText();

        mockMvc.perform(patch("/api/v1/atendimentos/{id}/situacao", immediateId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "situacao": "EM_ATENDIMENTO"
                                }
                                """))
                .andExpect(status().isOk());

        MvcResult priorityReview = mockMvc.perform(post("/api/v1/atendimentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "referenciaPaciente": "demo-prioridade",
                                  "queixaPrincipal": "Queixa fictícia",
                                  "sinaisAvaliacao": ["REVISAR_PRIORIDADE"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String priorityReviewId = objectMapper.readTree(priorityReview.getResponse().getContentAsString())
                .get("id").asText();

        mockMvc.perform(put("/api/v1/atendimentos/{id}/prioridade", priorityReviewId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "prioridade": "P1",
                                  "referenciaProfissional": "profissional-demo",
                                  "motivo": "Revisão fictícia"
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/atendimentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "referenciaPaciente": "demo-baixa-prioridade",
                                  "queixaPrincipal": "Queixa fictícia",
                                  "sinaisAvaliacao": []
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/atendimentos/fila/resumo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAguardando").value(2))
                .andExpect(jsonPath("$.quantidadePorPrioridade.P1").value(1))
                .andExpect(jsonPath("$.quantidadePorPrioridade.P2").value(0))
                .andExpect(jsonPath("$.quantidadePorPrioridade.P3").value(1));
    }

    @Test
    void acceptsPortugueseImmediateReviewSignal() throws Exception {
        mockMvc.perform(post("/api/v1/atendimentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "referenciaPaciente": "demo-imediato",
                                  "queixaPrincipal": "Queixa fictícia",
                                  "sinaisAvaliacao": ["REVISAR_IMEDIATAMENTE"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.prioridadeSugerida").value("P1"));
    }

    @Test
    void returnsNotFoundForUnknownEncounter() throws Exception {
        mockMvc.perform(get("/api/v1/atendimentos/00000000-0000-0000-0000-000000000001"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").exists());
    }

    @Test
    void rejectsInvalidRegistrationPayload() throws Exception {
        mockMvc.perform(post("/api/v1/atendimentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "referenciaPaciente": " ",
                                  "queixaPrincipal": "Queixa fictícia",
                                  "sinaisAvaliacao": []
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").exists());
    }
}
