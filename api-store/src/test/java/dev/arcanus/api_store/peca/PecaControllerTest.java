package dev.arcanus.api_store.peca;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:pecatest;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1",
        "app.admin.email=admin@teste.local",
        "app.admin.senha=senha-admin-123",
        "app.armazenamento.diretorio=target/test-arquivos-peca"
})
@AutoConfigureMockMvc
class PecaControllerTest {

    @Autowired
    private MockMvc mvc;

    private String access;
    private String categoriaId;

    @BeforeEach
    void preparar() throws Exception {
        MvcResult login = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@teste.local\",\"senha\":\"senha-admin-123\"}"))
                .andExpect(status().isOk())
                .andReturn();
        access = JsonPath.read(login.getResponse().getContentAsString(), "$.accessToken");

        String categorias = mvc.perform(get("/api/v1/categorias").header("Authorization", "Bearer " + access))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        categoriaId = JsonPath.read(categorias, "$[0].id");
    }

    @Test
    void criaPecaComCodigoCorETamanho() throws Exception {
        String catalogoId = criarCatalogo("Verão 2026");

        mvc.perform(post("/api/v1/catalogos/{id}/pecas", catalogoId)
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pecaJson("BL-001", "Preto", "M", 5000)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.codigo").value("BL-001"))
                .andExpect(jsonPath("$.cor").value("Preto"))
                .andExpect(jsonPath("$.tamanho").value("M"))
                .andExpect(jsonPath("$.custo").value(5000))
                .andExpect(jsonPath("$.categoriaId").value(categoriaId));
    }

    @Test
    void bloqueiaPecaDuplicadaNoMesmoCatalogo() throws Exception {
        String catalogoId = criarCatalogo("Duplicidade");

        mvc.perform(post("/api/v1/catalogos/{id}/pecas", catalogoId)
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pecaJson("BL-001", "Preto", "M", 5000)))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/v1/catalogos/{id}/pecas", catalogoId)
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pecaJson("bl-001", "Preto", "M", 5000)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("peca-duplicada"));
    }

    @Test
    void permiteMesmoCodigoEmOutroCatalogo() throws Exception {
        String primeiro = criarCatalogo("Primeiro");
        String segundo = criarCatalogo("Segundo");

        mvc.perform(post("/api/v1/catalogos/{id}/pecas", primeiro)
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pecaJson("BL-001", "Preto", "M", 5000)))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/v1/catalogos/{id}/pecas", segundo)
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pecaJson("BL-001", "Preto", "M", 5000)))
                .andExpect(status().isCreated());
    }

    @Test
    void permiteCustoNulo() throws Exception {
        String catalogoId = criarCatalogo("Sem custo");

        mvc.perform(post("/api/v1/catalogos/{id}/pecas", catalogoId)
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"codigo":"SM-001","cor":"Branco","tamanho":"P","categoriaId":"%s","custo":null}
                                """.formatted(categoriaId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.custo").doesNotExist());
    }

    @Test
    void rejeitaCustoNegativo() throws Exception {
        String catalogoId = criarCatalogo("Custo negativo");

        mvc.perform(post("/api/v1/catalogos/{id}/pecas", catalogoId)
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pecaJson("NG-001", "Cinza", "G", -1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.custo").isNotEmpty());
    }

    private String criarCatalogo(String nome) throws Exception {
        String fabricante = mvc.perform(post("/api/v1/fabricantes")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Fábrica %s\",\"minimoPadrao\":12}".formatted(UUID.randomUUID())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String fabricanteId = JsonPath.read(fabricante, "$.id");

        String resposta = mvc.perform(post("/api/v1/catalogos")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"%s","fabricanteId":"%s","validadeInicio":"2026-11-01","validadeFim":"2026-12-31","comissao":15.00}
                                """.formatted(nome, fabricanteId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.id");
    }

    private String pecaJson(String codigo, String cor, String tamanho, long custo) {
        return """
                {"codigo":"%s","cor":"%s","tamanho":"%s","categoriaId":"%s","custo":%d}
                """.formatted(codigo, cor, tamanho, categoriaId, custo);
    }
}
