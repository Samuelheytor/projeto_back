package com.ecocuiaba;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import java.util.Map;
import java.time.LocalDate;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"RECICLATEC_ADMIN_EMAIL=admin-test@example.invalid","RECICLATEC_ADMIN_PASSWORD=integration-test-password"})
@ActiveProfiles("dev")
@AutoConfigureMockMvc
class PortalIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    String token(String path, Map<String,?> data) throws Exception {
        return json.readTree(mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(data)))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.accessToken").isString())
            .andReturn().getResponse().getContentAsString()).path("data").path("accessToken").asText();
    }
    @Test void publicPagesAndAuthentication() throws Exception {
        mvc.perform(get("/index.html")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Recicla Tec")));
        mvc.perform(get("/servicos.html")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("categorias disponíveis")));
        mvc.perform(get("/assets/css/style.css")).andExpect(status().isOk());
        mvc.perform(get("/quiz.html")).andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("data-quiz")));
        mvc.perform(get("/categories")).andExpect(status().isOk()).andExpect(jsonPath("$.data[0].id").isNumber());
        mvc.perform(get("/collection-orders/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/users/me").header("Authorization","Bearer invalid")).andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/register/citizen").contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isBadRequest());
        String citizen=token("/auth/register/citizen",Map.of("email","citizen-test@example.invalid","password","test-password-123","fullName","Cidadão Teste"));
        mvc.perform(get("/users/me").header("Authorization","Bearer "+citizen)).andExpect(status().isOk());
        mvc.perform(get("/admin/companies").header("Authorization","Bearer "+citizen)).andExpect(status().isForbidden());
        mvc.perform(get("/admin/reports/orders-by-status").header("Authorization","Bearer "+citizen)).andExpect(status().isForbidden());
    }

    @Test void completeCollectionFlow() throws Exception {
        String admin=token("/auth/login",Map.of("email","admin-test@example.invalid","password","integration-test-password"));
        JsonNode categories=json.readTree(mvc.perform(get("/categories")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).path("data");
        long category=categories.get(0).path("id").asLong();
        String company=token("/auth/register/company",Map.ofEntries(
            Map.entry("email","company-test@example.invalid"),Map.entry("password","test-password-123"),Map.entry("fullName","Empresa Teste"),
            Map.entry("corporateName","Coletora fictícia de teste"),Map.entry("cnpj","00000000000100"),Map.entry("address","Endereço fictício"),
            Map.entry("latitude",-15.60),Map.entry("longitude",-56.10),Map.entry("serviceRadiusKm",50),
            Map.entry("licenseNumber","TESTE"),Map.entry("licenseIssuingBody","Órgão fictício"),
            Map.entry("licenseIssueDate",LocalDate.now().minusDays(1).toString()),Map.entry("licenseExpiryDate",LocalDate.now().plusYears(1).toString()),
            Map.entry("categoryIds",java.util.List.of(category))));
        JsonNode companies=json.readTree(mvc.perform(get("/admin/companies").header("Authorization","Bearer "+admin)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).path("data").path("content");
        long companyId=0;
        for(JsonNode c:companies) if(c.path("cnpj").asText().equals("00000000000100")) companyId=c.path("id").asLong();
        org.junit.jupiter.api.Assertions.assertTrue(companyId>0);
        mvc.perform(put("/admin/companies/"+companyId+"/approve").header("Authorization","Bearer "+admin)).andExpect(status().isOk());
        mvc.perform(get("/companies/nearby").param("latitude","-15.60").param("longitude","-56.10").param("radiusKm","10").param("categoryId",String.valueOf(category))).andExpect(status().isOk()).andExpect(jsonPath("$.data[0].id").value(companyId));
        var pointData=Map.of("name","Ponto fictício","address","Rua fictícia, 100","neighborhood","Centro","city","Cuiabá","phone","6500000000","openingHours","Segunda a sexta","serviceMode","BOTH","categoryIds",java.util.List.of(category),"active",true);
        JsonNode point=json.readTree(mvc.perform(post("/collection-points").header("Authorization","Bearer "+company).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(pointData)))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).path("data");
        long pointId=point.path("id").asLong();
        mvc.perform(get("/collection-points").param("q","Centro").param("categoryId",String.valueOf(category))).andExpect(status().isOk()).andExpect(jsonPath("$.data[0].id").value(pointId));
        mvc.perform(get("/collection-points/me").header("Authorization","Bearer "+company)).andExpect(status().isOk()).andExpect(jsonPath("$.data[0].name").value("Ponto fictício"));
        mvc.perform(put("/collection-points/"+pointId).header("Authorization","Bearer "+company).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(pointData))).andExpect(status().isOk());
        String citizen=token("/auth/register/citizen",Map.of("email","flow-test@example.invalid","password","test-password-123","fullName","Cidadão Fluxo"));
        JsonNode order=json.readTree(mvc.perform(post("/collection-orders").header("Authorization","Bearer "+citizen).contentType(MediaType.APPLICATION_JSON)
            .content(json.writeValueAsString(Map.of("categoryId",category,"latitude",-15.60,"longitude",-56.10,"pickupAddress","Endereço de teste"))))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString()).path("data");
        long id=order.path("id").asLong();
        org.junit.jupiter.api.Assertions.assertEquals(companyId,order.path("company").path("id").asLong());
        for(String action:java.util.List.of("accept","start"))
            mvc.perform(put("/collection-orders/"+id+"/"+action).header("Authorization","Bearer "+company)).andExpect(status().isOk());
        mvc.perform(put("/collection-orders/"+id+"/complete").header("Authorization","Bearer "+company).contentType(MediaType.APPLICATION_JSON).content("{\"weightKg\":2.5,\"quantity\":1}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("COMPLETED"));
        mvc.perform(post("/collection-orders/"+id+"/rating").header("Authorization","Bearer "+citizen).contentType(MediaType.APPLICATION_JSON).content("{\"score\":5}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.rating.score").value(5));
        mvc.perform(get("/admin/reports/orders-by-status").header("Authorization","Bearer "+admin)).andExpect(status().isOk()).andExpect(jsonPath("$.data.data.COMPLETED").value(1));
        mvc.perform(get("/admin/reports/waste-by-company").header("Authorization","Bearer "+admin)).andExpect(status().isOk()).andExpect(jsonPath("$.data.data[\'Coletora fictícia de teste\']").value(2.5));
        mvc.perform(delete("/collection-points/"+pointId).header("Authorization","Bearer "+citizen)).andExpect(status().isForbidden());
        mvc.perform(delete("/collection-points/"+pointId).header("Authorization","Bearer "+company)).andExpect(status().isOk());
        mvc.perform(get("/collection-points").param("q","Centro")).andExpect(status().isOk()).andExpect(jsonPath("$.data").isEmpty());
        mvc.perform(get("/admin/reports/collection-efficiency").header("Authorization","Bearer "+admin)).andExpect(status().isOk()).andExpect(jsonPath("$.data.data.completedOrders").value(1));
    }
}
