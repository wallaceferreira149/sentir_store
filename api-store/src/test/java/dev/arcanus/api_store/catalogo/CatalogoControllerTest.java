package dev.arcanus.api_store.catalogo;

import com.jayway.jsonpath.JsonPath;
import dev.arcanus.api_store.legacy.auth.TokenService;
import dev.arcanus.api_store.legacy.catalogo.entity.CatalogoLink;
import dev.arcanus.api_store.legacy.catalogo.repository.CatalogoLinkRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:catalogotest;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1",
        "app.admin.email=admin@teste.local",
        "app.admin.senha=senha-admin-123",
        "app.armazenamento.diretorio=target/test-arquivos-catalogo",
        "app.site.url=https://renatastore.test"
})
@AutoConfigureMockMvc
class CatalogoControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private CatalogoLinkRepository links;

    @Autowired
    private TokenService tokens;

    private String access;
    private String fabricanteId;

    @BeforeEach
    void preparar() throws Exception {
        MvcResult login = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@teste.local\",\"senha\":\"senha-admin-123\"}"))
                .andExpect(status().isOk())
                .andReturn();
        access = JsonPath.read(login.getResponse().getContentAsString(), "$.accessToken");
        fabricanteId = criarFabricante("Fábrica " + UUID.randomUUID());
    }

    @Test
    void criaCatalogoComComissaoEMinimo() throws Exception {
        mvc.perform(post("/api/v1/catalogos")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(catalogoJson("Verão 2026", "15.00", "2026-11-01", "2026-12-31")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.comissao").value(15.0))
                .andExpect(jsonPath("$.minimoPecas").value(12))
                .andExpect(jsonPath("$.status").value("RASCUNHO"))
                .andExpect(jsonPath("$.fabricanteId").value(fabricanteId));
    }

    @Test
    void rejeitaComissaoForaDoIntervalo() throws Exception {
        mvc.perform(post("/api/v1/catalogos")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(catalogoJson("Comissão inválida", "150.00", "2026-11-01", "2026-12-31")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.comissao").isNotEmpty());
    }

    @Test
    void rejeitaValidadeInvertida() throws Exception {
        mvc.perform(post("/api/v1/catalogos")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(catalogoJson("Validade invertida", "15.00", "2026-12-31", "2026-11-01")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.periodoValido").isNotEmpty());
    }

    @Test
    void percorreTransicoesValidasDeStatus() throws Exception {
        String id = criarCatalogo("Transições", "15.00", "2026-11-01", "2026-12-31");

        for (String status : new String[]{"ABERTO", "EM_FECHAMENTO", "FECHADO"}) {
            mvc.perform(patch("/api/v1/catalogos/{id}/status", id)
                            .header("Authorization", "Bearer " + access)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"status\":\"%s\"}".formatted(status)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(status));
        }
    }

    @Test
    void bloqueiaTransicaoInvalida() throws Exception {
        String id = criarCatalogo("Transição inválida", "15.00", "2026-11-01", "2026-12-31");

        mvc.perform(patch("/api/v1/catalogos/{id}/status", id)
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"FECHADO\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("transicao-invalida"));
    }

    @Test
    void geraLinkApenasComCatalogoPublicadoERevogaAoReemitir() throws Exception {
        String id = criarCatalogo("Com link", "15.00", "2026-11-01", "2026-12-31");

        mvc.perform(post("/api/v1/catalogos/{id}/link", id).header("Authorization", "Bearer " + access))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("catalogo-sem-link"));

        publicar(id);

        String primeiro = mvc.perform(post("/api/v1/catalogos/{id}/link", id)
                        .header("Authorization", "Bearer " + access))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value(org.hamcrest.Matchers.startsWith("https://renatastore.test/catalogo/")))
                .andReturn().getResponse().getContentAsString();
        String tokenAntigo = JsonPath.read(primeiro, "$.token");

        String segundo = mvc.perform(post("/api/v1/catalogos/{id}/link", id)
                        .header("Authorization", "Bearer " + access))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String tokenNovo = JsonPath.read(segundo, "$.token");

        assertThat(tokenNovo).isNotEqualTo(tokenAntigo);
        CatalogoLink linkNovo = links.findByTokenHashAndAtivoTrue(tokens.hash(tokenNovo)).orElseThrow();
        assertThat(linkNovo.getCatalogo().getId()).isEqualTo(UUID.fromString(id));
        assertThat(links.findByTokenHashAndAtivoTrue(tokens.hash(tokenAntigo))).isEmpty();
    }

    @Test
    void anexaPdfEserveOArquivoPublicamente() throws Exception {
        String id = criarCatalogo("Com arquivo", "15.00", "2026-11-01", "2026-12-31");

        MockMultipartFile pdf = new MockMultipartFile(
                "arquivo", "catalogo.pdf", "application/pdf", "%PDF-1.4 teste".getBytes(StandardCharsets.UTF_8));

        String resposta = mvc.perform(multipart("/api/v1/catalogos/{id}/arquivos", id)
                        .file(pdf)
                        .param("tipo", "PDF")
                        .header("Authorization", "Bearer " + access))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipo").value("PDF"))
                .andExpect(jsonPath("$.url").isNotEmpty())
                .andReturn().getResponse().getContentAsString();

        String url = JsonPath.read(resposta, "$.url");

        mvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"));
    }

    @Test
    void rejeitaArquivoDeTipoNaoPermitido() throws Exception {
        String id = criarCatalogo("Arquivo inválido", "15.00", "2026-11-01", "2026-12-31");
        MockMultipartFile txt = new MockMultipartFile(
                "arquivo", "nota.txt", "text/plain", "texto".getBytes(StandardCharsets.UTF_8));

        mvc.perform(multipart("/api/v1/catalogos/{id}/arquivos", id)
                        .file(txt)
                        .param("tipo", "PDF")
                        .header("Authorization", "Bearer " + access))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("arquivo-tipo-invalido"));
    }

    @Test
    void removeArquivoDoCatalogo() throws Exception {
        String id = criarCatalogo("Remover arquivo", "15.00", "2026-11-01", "2026-12-31");
        MockMultipartFile pdf = new MockMultipartFile(
                "arquivo", "catalogo.pdf", "application/pdf", "%PDF-1.4".getBytes(StandardCharsets.UTF_8));

        String resposta = mvc.perform(multipart("/api/v1/catalogos/{id}/arquivos", id)
                        .file(pdf)
                        .param("tipo", "PDF")
                        .header("Authorization", "Bearer " + access))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String arquivoId = JsonPath.read(resposta, "$.id");

        mvc.perform(delete("/api/v1/catalogos/{id}/arquivos/{arquivoId}", id, arquivoId)
                        .header("Authorization", "Bearer " + access))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/v1/catalogos/{id}/arquivos", id).header("Authorization", "Bearer " + access))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    private String criarFabricante(String nome) throws Exception {
        String resposta = mvc.perform(post("/api/v1/fabricantes")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"%s\",\"contato\":\"(61) 99999-0000\",\"minimoPadrao\":12}"
                                .formatted(nome)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.id");
    }

    private String criarCatalogo(String nome, String comissao, String inicio, String fim) throws Exception {
        String resposta = mvc.perform(post("/api/v1/catalogos")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(catalogoJson(nome, comissao, inicio, fim)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.id");
    }

    private void publicar(String id) throws Exception {
        mvc.perform(patch("/api/v1/catalogos/{id}/status", id)
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"ABERTO\"}"))
                .andExpect(status().isOk());
    }

    private String catalogoJson(String nome, String comissao, String inicio, String fim) {
        return """
                {"nome":"%s","fabricanteId":"%s","validadeInicio":"%s","validadeFim":"%s",
                 "comissao":%s,"minimoPecas":12,"prazoConfirmacaoHoras":48,"prazoEstoqueHoras":48,"prazoPagamentoHoras":48}
                """.formatted(nome, fabricanteId, inicio, fim, comissao);
    }
}
