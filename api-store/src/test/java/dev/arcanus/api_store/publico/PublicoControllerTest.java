package dev.arcanus.api_store.publico;

import com.jayway.jsonpath.JsonPath;
import dev.arcanus.api_store.legacy.auth.TokenService;
import dev.arcanus.api_store.legacy.cliente.Telefone;
import dev.arcanus.api_store.modules.store.entities.Cliente;
import dev.arcanus.api_store.legacy.cliente.entity.ClienteSessao;
import dev.arcanus.api_store.legacy.cliente.repository.ClienteRepository;
import dev.arcanus.api_store.legacy.cliente.repository.ClienteSessaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockCookie;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:publicotest;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1",
        "app.admin.email=admin@teste.local",
        "app.admin.senha=senha-admin-123",
        "app.armazenamento.diretorio=target/test-arquivos-publico",
        "app.site.url=https://renatastore.test"
})
@AutoConfigureMockMvc
class PublicoControllerTest {

    private String telefone;
    private UUID lojaId;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ClienteRepository clientes;

    @Autowired
    private ClienteSessaoRepository sessoes;

    @Autowired
    private TokenService tokens;

    private String access;
    private String catalogoId;
    private String tokenLink;
    private String codigoCliente;

    @BeforeEach
    void preparar() throws Exception {
        MvcResult login = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@teste.local\",\"senha\":\"senha-admin-123\"}"))
                .andExpect(status().isOk())
                .andReturn();
        String corpoLogin = login.getResponse().getContentAsString();
        access = JsonPath.read(corpoLogin, "$.accessToken");
        lojaId = UUID.fromString(JsonPath.read(corpoLogin, "$.usuario.lojaId"));
        telefone = "(61) 9" + String.format("%08d", java.util.concurrent.ThreadLocalRandom.current().nextInt(100_000_000));

        String cliente = mvc.perform(post("/api/v1/clientes")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Marina Costa","telefone":"%s","consentimento":true}
                                """.formatted(telefone)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        codigoCliente = JsonPath.read(cliente, "$.codigoAcesso");

        catalogoId = criarCatalogoPublicado();
        tokenLink = gerarLink(catalogoId);
        criarPeca(catalogoId);
    }

    @Test
    void abreCatalogoPeloLinkSemExporCustoNemDadosDaCliente() throws Exception {
        mvc.perform(get("/api/v1/publico/catalogos/{token}", tokenLink))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").isNotEmpty())
                .andExpect(jsonPath("$.aceitaSelecao").value(true))
                .andExpect(jsonPath("$.pecas.length()").value(1))
                .andExpect(jsonPath("$.pecas[0].codigo").value("BL-001"))
                .andExpect(jsonPath("$.pecas[0].precoCentavos").value(5790))
                .andExpect(jsonPath("$.pecas[0].custo").doesNotExist())
                .andExpect(content().string(not(containsString("Marina Costa"))));
    }

    @Test
    void identificaComTelefoneECodigoECriaCookieDeSessao() throws Exception {
        MvcResult resultado = mvc.perform(post("/api/v1/publico/catalogos/{token}/identificar", tokenLink)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"telefone":"%s","codigo":"%s"}
                                """.formatted(telefone, codigoCliente)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Marina Costa"))
                .andReturn();

        String setCookie = resultado.getResponse().getHeader(HttpHeaders.SET_COOKIE);
        assertThat(setCookie).contains("sessao_cliente=").contains("HttpOnly");

        String tokenSessao = setCookie.split(";")[0].split("=", 2)[1];

        mvc.perform(get("/api/v1/publico/sessao").cookie(new MockCookie("sessao_cliente", tokenSessao)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Marina Costa"));
    }

    @Test
    void rejeitaCodigoErrado() throws Exception {
        mvc.perform(post("/api/v1/publico/catalogos/{token}/identificar", tokenLink)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"telefone":"%s","codigo":"XXXXXXXX"}
                                """.formatted(telefone)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void bloqueiaIdentificacaoAposCincoErros() throws Exception {
        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/api/v1/publico/catalogos/{token}/identificar", tokenLink)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"telefone":"%s","codigo":"XXXXXXXX"}
                                    """.formatted(telefone)))
                    .andExpect(status().isUnauthorized());
        }

        mvc.perform(post("/api/v1/publico/catalogos/{token}/identificar", tokenLink)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"telefone":"%s","codigo":"%s"}
                                """.formatted(telefone, codigoCliente)))
                .andExpect(status().isLocked());
    }

    @Test
    void sessaoExpiradaRetorna401() throws Exception {
        Cliente cliente = clientes.findByLojaIdAndTelefone(
                lojaId, Telefone.normalizar(telefone)).orElseThrow();

        ClienteSessao sessao = new ClienteSessao();
        sessao.setCliente(cliente);
        sessao.setTokenHash(tokens.hash("sessao-expirada"));
        sessao.setExpiraEm(Instant.now().minusSeconds(60));
        sessao.setUltimoUsoEm(Instant.now().minusSeconds(3600));
        sessoes.saveAndFlush(sessao);

        mvc.perform(get("/api/v1/publico/sessao").cookie(new MockCookie("sessao_cliente", "sessao-expirada")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Sessão inválida"));
    }

    @Test
    void catalogoFechadoContinuaVisivelMasNaoAceitaSelecao() throws Exception {
        mudarStatus("EM_FECHAMENTO");
        mudarStatus("FECHADO");

        mvc.perform(get("/api/v1/publico/catalogos/{token}", tokenLink))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FECHADO"))
                .andExpect(jsonPath("$.aceitaSelecao").value(false));
    }

    @Test
    void linkRevogadoRetorna404() throws Exception {
        mvc.perform(delete("/api/v1/catalogos/{id}/link", catalogoId)
                        .header("Authorization", "Bearer " + access))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/v1/publico/catalogos/{token}", tokenLink))
                .andExpect(status().isNotFound());
    }

    private String criarCatalogoPublicado() throws Exception {
        String fabricante = mvc.perform(post("/api/v1/fabricantes")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Fábrica %s\",\"minimoPadrao\":12}".formatted(UUID.randomUUID())))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String fabricanteId = JsonPath.read(fabricante, "$.id");

        String catalogo = mvc.perform(post("/api/v1/catalogos")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Verão 2026","fabricanteId":"%s","validadeInicio":"2026-11-01",
                                 "validadeFim":"2026-12-31","comissao":15.00,"minimoPecas":12}
                                """.formatted(fabricanteId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(catalogo, "$.id");

        mvc.perform(patch("/api/v1/catalogos/{id}/status", id)
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"ABERTO\"}"))
                .andExpect(status().isOk());

        return id;
    }

    private String gerarLink(String id) throws Exception {
        String resposta = mvc.perform(post("/api/v1/catalogos/{id}/link", id)
                        .header("Authorization", "Bearer " + access))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.token");
    }

    private void criarPeca(String catalogoId) throws Exception {
        String categorias = mvc.perform(get("/api/v1/categorias").header("Authorization", "Bearer " + access))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String categoriaId = JsonPath.read(categorias, "$[0].id");

        mvc.perform(post("/api/v1/catalogos/{id}/pecas", catalogoId)
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"codigo":"BL-001","cor":"Preto","tamanho":"M","categoriaId":"%s","custo":5000}
                                """.formatted(categoriaId)))
                .andExpect(status().isCreated());
    }

    private void mudarStatus(String status) throws Exception {
        mvc.perform(patch("/api/v1/catalogos/{id}/status", catalogoId)
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"%s\"}".formatted(status)))
                .andExpect(status().isOk());
    }
}
