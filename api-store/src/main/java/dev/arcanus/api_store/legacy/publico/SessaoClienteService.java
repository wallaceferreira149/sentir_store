package dev.arcanus.api_store.legacy.publico;

import dev.arcanus.api_store.legacy.auth.TokenService;
import dev.arcanus.api_store.modules.store.entities.Cliente;
import dev.arcanus.api_store.legacy.cliente.entity.ClienteSessao;
import dev.arcanus.api_store.legacy.cliente.repository.ClienteSessaoRepository;
import dev.arcanus.api_store.legacy.comum.NaoAutenticadoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

@Service
public class SessaoClienteService {

    public static final String COOKIE = "sessao_cliente";
    public static final Duration VALIDADE = Duration.ofDays(30);

    private final ClienteSessaoRepository sessoes;
    private final TokenService tokens;
    private final SecureRandom aleatorio = new SecureRandom();

    public SessaoClienteService(ClienteSessaoRepository sessoes, TokenService tokens) {
        this.sessoes = sessoes;
        this.tokens = tokens;
    }

    @Transactional
    public String criar(Cliente cliente) {
        byte[] bytes = new byte[32];
        aleatorio.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        ClienteSessao sessao = new ClienteSessao();
        sessao.setCliente(cliente);
        sessao.setTokenHash(tokens.hash(token));
        sessao.setExpiraEm(Instant.now().plus(VALIDADE));
        sessao.setUltimoUsoEm(Instant.now());
        sessoes.save(sessao);

        return token;
    }

    @Transactional
    public Cliente validar(String token) {
        if (token == null || token.isBlank()) {
            throw new NaoAutenticadoException("Informe o código de acesso para continuar.");
        }
        ClienteSessao sessao = sessoes.findByTokenHash(tokens.hash(token))
                .orElseThrow(() -> new NaoAutenticadoException("Sessão inválida."));
        if (sessao.getExpiraEm().isBefore(Instant.now())) {
            throw new NaoAutenticadoException("Sessão expirada. Identifique-se novamente.");
        }
        Cliente cliente = sessao.getCliente();
        if (!cliente.isAtivo()) {
            throw new NaoAutenticadoException("Acesso desativado.");
        }
        sessao.setUltimoUsoEm(Instant.now());
        sessoes.save(sessao);
        return cliente;
    }

    @Transactional
    public void encerrar(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
        sessoes.findByTokenHash(tokens.hash(token)).ifPresent(sessoes::delete);
    }
}
