package dev.arcanus.api_store.lead;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:leadtest;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1",
        "app.admin.email=admin@teste.local",
        "app.admin.senha=senha-admin-123",
        "app.armazenamento.diretorio=target/test-arquivos-lead"
})
@AutoConfigureMockMvc
class LeadControllerTest {

    @Autowired
    private MockMvc mvc;

    private String access;

    @BeforeEach
    void preparar() throws Exception {
        MvcResult login = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@teste.local\",\"senha\":\"senha-admin-123\"}"))
                .andExpect(status().isOk())
                .andReturn();
        access = JsonPath.read(login.getResponse().getContentAsString(), "$.accessToken");
    }

    @Test
    void criaLeadValidoEPermiteConsultarNoAdmin() throws Exception {
        mvc.perform(de("10.0.0.1", leadJson("Joana Prado", "(61) 96111-1111", "Brasília", true)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.nome").value("Joana Prado"))
                .andExpect(jsonPath("$.telefone").value("(61) 96111-1111"))
                .andExpect(jsonPath("$.cidade").value("Brasília"))
                .andExpect(jsonPath("$.origem").value("landing"))
                .andExpect(jsonPath("$.consentimentoEm").isNotEmpty());

        mvc.perform(get("/api/v1/leads?busca=Joana").header("Authorization", "Bearer " + access))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].nome").value("Joana Prado"))
                .andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void rejeitaLeadSemConsentimento() throws Exception {
        mvc.perform(de("10.0.0.2", leadJson("Sem Consentimento", "(61) 96222-2222", null, false)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.consentimento").isNotEmpty());
    }

    @Test
    void bloqueiaTelefoneDuplicadoEm24h() throws Exception {
        mvc.perform(de("10.0.0.3", leadJson("Primeiro", "(61) 96333-3333", null, true)))
                .andExpect(status().isCreated());

        mvc.perform(de("10.0.0.3", leadJson("Segundo", "(61) 96333-3333", null, true)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("lead-duplicado"));
    }

    @Test
    void limitaEnviosPorIp() throws Exception {
        for (int i = 1; i <= 5; i++) {
            mvc.perform(de("10.0.0.4", leadJson("Lead " + i, "(61) 9644%05d".formatted(i), null, true)))
                    .andExpect(status().isCreated());
        }

        mvc.perform(de("10.0.0.4", leadJson("Lead 6", "(61) 964400006", null, true)))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.codigo").value("muitas-requisicoes"));
    }

    @Test
    void descartaEnvioComHoneypotPreenchido() throws Exception {
        mvc.perform(de("10.0.0.5", """
                        {"nome":"Robô","telefone":"(61) 96555-5555","consentimento":true,"website":"http://spam"}
                        """))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/v1/leads").param("busca", "Robô").header("Authorization", "Bearer " + access))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0));
    }

    private MockHttpServletRequestBuilder de(String ip, String corpo) {
        return post("/api/v1/leads")
                .contentType(MediaType.APPLICATION_JSON)
                .content(corpo)
                .with(requisicao -> {
                    requisicao.setRemoteAddr(ip);
                    return requisicao;
                });
    }

    private String leadJson(String nome, String telefone, String cidade, boolean consentimento) {
        String cidadeJson = cidade == null ? "null" : "\"%s\"".formatted(cidade);
        return """
                {"nome":"%s","telefone":"%s","cidade":%s,"consentimento":%s}
                """.formatted(nome, telefone, cidadeJson, consentimento);
    }
}
