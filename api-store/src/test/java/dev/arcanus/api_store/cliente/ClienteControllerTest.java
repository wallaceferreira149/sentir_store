package dev.arcanus.api_store.cliente;

import com.jayway.jsonpath.JsonPath;
import dev.arcanus.api_store.legacy.cliente.CodigoAcessoService;
import dev.arcanus.api_store.modules.store.entities.Cliente;
import dev.arcanus.api_store.legacy.cliente.repository.ClienteRepository;
import dev.arcanus.api_store.modules.store.entities.Loja;
import dev.arcanus.api_store.legacy.loja.repository.LojaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:clientetest;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1",
        "app.admin.email=admin@teste.local",
        "app.admin.senha=senha-admin-123"
})
@AutoConfigureMockMvc
class ClienteControllerTest {

    private static final String ADMIN_EMAIL = "admin@teste.local";
    private static final String ADMIN_SENHA = "senha-admin-123";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ClienteRepository clientes;

    @Autowired
    private LojaRepository lojas;

    @Autowired
    private CodigoAcessoService codigos;

    private String access;
    private UUID lojaId;

    @BeforeEach
    void autenticar() throws Exception {
        MvcResult resultado = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"senha\":\"%s\"}".formatted(ADMIN_EMAIL, ADMIN_SENHA)))
                .andExpect(status().isOk())
                .andReturn();
        String corpo = resultado.getResponse().getContentAsString();
        access = JsonPath.read(corpo, "$.accessToken");
        lojaId = UUID.fromString(JsonPath.read(corpo, "$.usuario.lojaId"));
    }

    @Test
    void criaClienteComCodigoDeAcesso() throws Exception {
        mvc.perform(post("/api/v1/clientes")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(clienteJson("Ana Souza", "(61) 98888-1111")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.telefone").value("+5561988881111"))
                .andExpect(jsonPath("$.codigoAcesso").isNotEmpty())
                .andExpect(jsonPath("$.consentimentoEm").isNotEmpty())
                .andExpect(jsonPath("$.enderecos.length()").value(1))
                .andExpect(jsonPath("$.enderecos[0].padrao").value(true));
    }

    @Test
    void rejeitaTelefoneDuplicadoNaMesmaLoja() throws Exception {
        String corpo = clienteJson("Beatriz Lima", "(61) 97777-2222");
        mvc.perform(post("/api/v1/clientes")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/v1/clientes")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(clienteJson("Beatriz Outra", "61977772222")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("telefone-duplicado"));
    }

    @Test
    void rejeitaCadastroSemConsentimento() throws Exception {
        mvc.perform(post("/api/v1/clientes")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Sem Consentimento","telefone":"(61) 96666-3333","consentimento":false}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.consentimento").isNotEmpty());
    }

    @Test
    void listaApenasClientesDaPropriaLoja() throws Exception {
        mvc.perform(post("/api/v1/clientes")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(clienteJson("Cliente Da Loja", "(61) 95555-4444")))
                .andExpect(status().isCreated());

        Loja outra = new Loja();
        outra.setNome("Outra Loja");
        outra.setCnpj("99888777000166");
        lojas.saveAndFlush(outra);

        Cliente deOutraLoja = new Cliente();
        deOutraLoja.setLoja(outra);
        deOutraLoja.setNome("Cliente De Outra Loja");
        deOutraLoja.setTelefone("+5561944445555");
        deOutraLoja.setCodigoAcessoHash(codigos.hash("AAAAAAAA"));
        deOutraLoja.setConsentimentoEm(Instant.now());
        deOutraLoja.setConsentimentoTexto("Aceito.");
        clientes.saveAndFlush(deOutraLoja);

        mvc.perform(get("/api/v1/clientes").header("Authorization", "Bearer " + access))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[?(@.nome == 'Cliente Da Loja')]").exists())
                .andExpect(jsonPath("$.itens[?(@.nome == 'Cliente De Outra Loja')]").doesNotExist());
    }

    @Test
    void mantemApenasUmEnderecoPadrao() throws Exception {
        String corpo = mvc.perform(post("/api/v1/clientes")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(clienteJson("Carla Dias", "(61) 94444-6666")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String clienteId = JsonPath.read(corpo, "$.id");

        mvc.perform(post("/api/v1/clientes/{id}/enderecos", clienteId)
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(enderecoJson("70000000", "Rua Nova", "20", true)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.padrao").value(true));

        mvc.perform(get("/api/v1/clientes/{id}/enderecos", clienteId)
                        .header("Authorization", "Bearer " + access))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[?(@.padrao == true)]", org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$[0].logradouro").value("Rua Nova"));
    }

    @Test
    void naoExpoeCodigoDeAcessoNasConsultas() throws Exception {
        String corpo = mvc.perform(post("/api/v1/clientes")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(clienteJson("Dora Alves", "(61) 93333-7777")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String clienteId = JsonPath.read(corpo, "$.id");

        mvc.perform(get("/api/v1/clientes/{id}", clienteId).header("Authorization", "Bearer " + access))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigoAcesso").doesNotExist());
    }

    @Test
    void reemitirCodigoInvalidaOCodigoAnterior() throws Exception {
        String corpo = mvc.perform(post("/api/v1/clientes")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(clienteJson("Elisa Prado", "(61) 92222-8888")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String clienteId = JsonPath.read(corpo, "$.id");
        String codigoAntigo = JsonPath.read(corpo, "$.codigoAcesso");

        String reemissao = mvc.perform(post("/api/v1/clientes/{id}/codigo-acesso", clienteId)
                        .header("Authorization", "Bearer " + access))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigoAcesso").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        String codigoNovo = JsonPath.read(reemissao, "$.codigoAcesso");

        assertThat(codigoNovo).isNotEqualTo(codigoAntigo);

        Cliente cliente = clientes.findById(UUID.fromString(clienteId)).orElseThrow();
        assertThat(codigos.confere(codigoNovo, cliente.getCodigoAcessoHash())).isTrue();
        assertThat(codigos.confere(codigoAntigo, cliente.getCodigoAcessoHash())).isFalse();
    }

    private String clienteJson(String nome, String telefone) {
        return """
                {"nome":"%s","telefone":"%s","consentimento":true,
                 "endereco":{"cep":"70000000","logradouro":"SQN 100","numero":"10","bairro":"Asa Norte","cidade":"Brasília","uf":"DF","padrao":true}}
                """.formatted(nome, telefone);
    }

    private String enderecoJson(String cep, String logradouro, String numero, boolean padrao) {
        return """
                {"cep":"%s","logradouro":"%s","numero":"%s","bairro":"Asa Sul","cidade":"Brasília","uf":"DF","padrao":%s}
                """.formatted(cep, logradouro, numero, padrao);
    }
}
