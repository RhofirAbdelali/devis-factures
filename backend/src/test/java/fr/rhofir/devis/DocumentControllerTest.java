package fr.rhofir.devis;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class DocumentControllerTest {

    @Autowired
    private MockMvc mvc;

    private final ObjectMapper json = new ObjectMapper();

    private long creerClient() throws Exception {
        String reponse = mvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Client Test\",\"adresse\":\"1 rue du Test\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(reponse).get("id").asLong();
    }

    private JsonNode creerDocument(String type, long clientId) throws Exception {
        String corps = "{\"type\":\"" + type + "\",\"clientId\":" + clientId + ","
                + "\"lignes\":[{\"description\":\"Site web\",\"quantite\":2,\"prixUnitaireHt\":100,\"tauxTva\":20}]}";
        String reponse = mvc.perform(post("/api/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corps))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(reponse);
    }

    @Test
    void creeUnDevisAvecTotauxEtNumero() throws Exception {
        JsonNode devis = creerDocument("DEVIS", creerClient());

        assertTrue(devis.get("numero").asText().startsWith("DEV-"));
        assertTrue(devis.get("statut").asText().equals("BROUILLON"));
        assertTrue(devis.get("totalHt").decimalValue().compareTo(new java.math.BigDecimal("200")) == 0);
        assertTrue(devis.get("totalTtc").decimalValue().compareTo(new java.math.BigDecimal("240")) == 0);
    }

    @Test
    void refuseUnDocumentSansLigne() throws Exception {
        long clientId = creerClient();
        mvc.perform(post("/api/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"DEVIS\",\"clientId\":" + clientId + ",\"lignes\":[]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void devisAccepteSeTransformeEnFacture() throws Exception {
        JsonNode devis = creerDocument("DEVIS", creerClient());
        long id = devis.get("id").asLong();

        mvc.perform(post("/api/documents/" + id + "/facture"))
                .andExpect(status().isConflict());

        mvc.perform(patch("/api/documents/" + id + "/statut")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"statut\":\"ACCEPTE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("ACCEPTE"));

        mvc.perform(post("/api/documents/" + id + "/facture"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("FACTURE"))
                .andExpect(jsonPath("$.numero").value(org.hamcrest.Matchers.startsWith("FAC-")));
    }

    @Test
    void unDevisNePeutPasEtrePaye() throws Exception {
        JsonNode devis = creerDocument("DEVIS", creerClient());
        mvc.perform(patch("/api/documents/" + devis.get("id").asLong() + "/statut")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"statut\":\"PAYE\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void exporteUnPdfValide() throws Exception {
        JsonNode facture = creerDocument("FACTURE", creerClient());
        byte[] pdf = mvc.perform(get("/api/documents/" + facture.get("id").asLong() + "/pdf"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn().getResponse().getContentAsByteArray();

        assertTrue(pdf.length > 500);
        assertTrue(new String(pdf, 0, 5).equals("%PDF-"));
    }
}
