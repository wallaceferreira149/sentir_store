package dev.arcanus.api_store.legacy.publico;

import dev.arcanus.api_store.legacy.publico.dto.CatalogoPublicoResponse;
import dev.arcanus.api_store.legacy.publico.dto.IdentificacaoRequest;
import dev.arcanus.api_store.legacy.publico.dto.SessaoClienteResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/api/v1/publico")
public class PublicoController {

    private final PublicoService publico;
    private final boolean cookieSeguro;

    public PublicoController(PublicoService publico, @Value("${app.site.url}") String urlSite) {
        this.publico = publico;
        this.cookieSeguro = urlSite.startsWith("https://");
    }

    @GetMapping("/catalogos/{token}")
    public CatalogoPublicoResponse catalogo(@PathVariable String token) {
        return publico.catalogo(token);
    }

    @PostMapping("/catalogos/{token}/identificar")
    public SessaoClienteResponse identificar(@PathVariable String token,
                                             @Valid @RequestBody IdentificacaoRequest request,
                                             HttpServletRequest http,
                                             HttpServletResponse response) {
        var resultado = publico.identificar(token, request.telefone(), request.codigo(), http.getRemoteAddr());
        response.addHeader(HttpHeaders.SET_COOKIE, cookie(resultado.tokenSessao(), SessaoClienteService.VALIDADE));
        return resultado.sessao();
    }

    @GetMapping("/sessao")
    public SessaoClienteResponse sessao(
            @CookieValue(name = SessaoClienteService.COOKIE, required = false) String tokenSessao) {
        return publico.sessao(tokenSessao);
    }

    @PostMapping("/sessao/sair")
    public ResponseEntity<Void> sair(
            @CookieValue(name = SessaoClienteService.COOKIE, required = false) String tokenSessao,
            HttpServletResponse response) {
        publico.sair(tokenSessao);
        response.addHeader(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO));
        return ResponseEntity.noContent().build();
    }

    private String cookie(String valor, Duration validade) {
        return ResponseCookie.from(SessaoClienteService.COOKIE, valor)
                .httpOnly(true)
                .secure(cookieSeguro)
                .path("/api/v1/publico")
                .sameSite("Lax")
                .maxAge(validade)
                .build()
                .toString();
    }
}
