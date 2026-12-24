package dev.arcanus.api_store.auth;

import com.jayway.jsonpath.JsonPath;
import dev.arcanus.api_store.modules.store.entities.Loja;
import dev.arcanus.api_store.legacy.loja.repository.LojaRepository;
import dev.arcanus.api_store.modules.auth.value_objects.Role;
import dev.arcanus.api_store.legacy.usuario.entity.Usuario;
import dev.arcanus.api_store.legacy.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:authtest;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH;DB_CLOSE_DELAY=-1",
        "app.admin.email=admin@teste.local",
        "app.admin.senha=senha-admin-123",
        "app.seguranca.tentativas-login=5",
        "app.seguranca.janela-tentativas=PT15M",
        "app.seguranca.bloqueio=PT15M"
})
@AutoConfigureMockMvc
class AuthControllerTest {

    private static final String ADMIN_EMAIL = "admin@teste.local";
    private static final String ADMIN_SENHA = "senha-admin-123";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private LojaRepository lojas;

    @Autowired
    private PasswordEncoder senhas;

    @Test
    void loginComCredenciaisValidasRetornaTokens() throws Exception {
        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credenciais(ADMIN_EMAIL, ADMIN_SENHA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(28800))
                .andExpect(jsonPath("$.usuario.email").value(ADMIN_EMAIL))
                .andExpect(jsonPath("$.usuario.papel").value("ADMIN"));
    }

    @Test
    void loginComSenhaErradaRetorna401() throws Exception {
        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credenciais(ADMIN_EMAIL, "senha-errada")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Credenciais inválidas"));
    }

    @Test
    void cincoFalhasBloqueiamContaMesmoComSenhaCorreta() throws Exception {
        criarUsuario("bloqueio@teste.local", "senha-correta-1", Role.LOJISTA);

        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(credenciais("bloqueio@teste.local", "errada")))
                    .andExpect(status().isUnauthorized());
        }

        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credenciais("bloqueio@teste.local", "senha-correta-1")))
                .andExpect(status().isLocked());
    }

    @Test
    void refreshRotacionaEInvalidaTokenAnterior() throws Exception {
        String primeiroRefresh = refreshTokenDoLogin(ADMIN_EMAIL, ADMIN_SENHA);

        String corpo = mvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"%s\"}".formatted(primeiroRefresh)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn().getResponse().getContentAsString();

        String segundoRefresh = JsonPath.read(corpo, "$.refreshToken");
        assertThat(segundoRefresh).isNotEqualTo(primeiroRefresh);

        mvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"%s\"}".formatted(primeiroRefresh)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logoutRevogaRefreshToken() throws Exception {
        String refresh = refreshTokenDoLogin(ADMIN_EMAIL, ADMIN_SENHA);

        mvc.perform(post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"%s\"}".formatted(refresh)))
                .andExpect(status().isNoContent());

        mvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"%s\"}".formatted(refresh)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void endpointProtegidoSemTokenRetorna401() throws Exception {
        mvc.perform(get("/api/v1/usuarios"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void lojistaRecebe403EmEndpointDeAdminEMesmoAssimAcessaProprioPerfil() throws Exception {
        criarUsuario("lojista@teste.local", "senha-lojista-1", Role.LOJISTA);
        String access = accessTokenDoLogin("lojista@teste.local", "senha-lojista-1");

        mvc.perform(get("/api/v1/usuarios").header("Authorization", "Bearer " + access))
                .andExpect(status().isForbidden());

        mvc.perform(get("/api/v1/usuarios/eu").header("Authorization", "Bearer " + access))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("lojista@teste.local"))
                .andExpect(jsonPath("$.papel").value("LOJISTA"));
    }

    @Test
    void adminCriaLojistaPelaApi() throws Exception {
        String access = accessTokenDoLogin(ADMIN_EMAIL, ADMIN_SENHA);
        String lojaId = lojas.findFirstByOrderByCriadoEmAsc().orElseThrow().getId().toString();

        mvc.perform(post("/api/v1/usuarios")
                        .header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Nova Lojista","email":"nova@teste.local","senha":"senha-nova-123","papel":"LOJISTA","lojaId":"%s"}
                                """.formatted(lojaId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.papel").value("LOJISTA"))
                .andExpect(jsonPath("$.lojaId").value(lojaId));
    }

    private void criarUsuario(String email, String senha, Role papel) {
        Loja loja = lojas.findFirstByOrderByCriadoEmAsc().orElseThrow();
        Usuario usuario = new Usuario();
        usuario.setLoja(loja);
        usuario.setNome("Usuário de Teste");
        usuario.setEmail(email);
        usuario.setSenhaHash(senhas.encode(senha));
        usuario.setPapel(papel);
        usuario.setAtivo(true);
        usuarios.save(usuario);
    }

    private String credenciais(String email, String senha) {
        return "{\"email\":\"%s\",\"senha\":\"%s\"}".formatted(email, senha);
    }

    private String corpoDoLogin(String email, String senha) throws Exception {
        MvcResult resultado = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(credenciais(email, senha)))
                .andExpect(status().isOk())
                .andReturn();
        return resultado.getResponse().getContentAsString();
    }

    private String accessTokenDoLogin(String email, String senha) throws Exception {
        return JsonPath.read(corpoDoLogin(email, senha), "$.accessToken");
    }

    private String refreshTokenDoLogin(String email, String senha) throws Exception {
        return JsonPath.read(corpoDoLogin(email, senha), "$.refreshToken");
    }
}
