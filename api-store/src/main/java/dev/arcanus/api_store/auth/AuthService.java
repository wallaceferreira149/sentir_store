package dev.arcanus.api_store.auth;

import dev.arcanus.api_store.auth.dto.TokenResponse;
import dev.arcanus.api_store.auth.dto.UsuarioResumo;
import dev.arcanus.api_store.comum.ContaBloqueadaException;
import dev.arcanus.api_store.usuario.entity.RefreshToken;
import dev.arcanus.api_store.usuario.entity.Usuario;
import dev.arcanus.api_store.usuario.repository.RefreshTokenRepository;
import dev.arcanus.api_store.usuario.repository.UsuarioRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {

    private final UsuarioRepository usuarios;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder senhas;
    private final TokenService tokens;
    private final TentativasLoginService tentativas;

    public AuthService(UsuarioRepository usuarios, RefreshTokenRepository refreshTokens,
                       PasswordEncoder senhas, TokenService tokens, TentativasLoginService tentativas) {
        this.usuarios = usuarios;
        this.refreshTokens = refreshTokens;
        this.senhas = senhas;
        this.tokens = tokens;
        this.tentativas = tentativas;
    }

    @Transactional
    public TokenResponse login(String email, String senha) {
        String chave = email.trim().toLowerCase(Locale.ROOT);
        tentativas.verificarBloqueio(chave);

        Usuario usuario = usuarios.findByEmailIgnoreCase(chave).orElse(null);
        if (usuario == null || !usuario.isAtivo() || !senhas.matches(senha, usuario.getSenhaHash())) {
            tentativas.registrarFalha(chave);
            throw new BadCredentialsException("Credenciais inválidas");
        }

        tentativas.limpar(chave);
        return emitirPar(usuario);
    }

    @Transactional
    public TokenResponse refresh(String refreshToken) {
        RefreshToken atual = refreshTokens.findByTokenHash(tokens.hash(refreshToken))
                .orElseThrow(() -> new BadCredentialsException("Refresh token inválido"));

        if (atual.getRevogadoEm() != null || atual.getExpiraEm().isBefore(Instant.now())) {
            throw new BadCredentialsException("Refresh token expirado ou revogado");
        }

        Usuario usuario = atual.getUsuario();
        if (!usuario.isAtivo()) {
            throw new BadCredentialsException("Usuário inativo");
        }

        atual.setRevogadoEm(Instant.now());
        refreshTokens.save(atual);

        return emitirPar(usuario);
    }

    @Transactional
    public void logout(String refreshToken) {
        refreshTokens.findByTokenHash(tokens.hash(refreshToken)).ifPresent(token -> {
            if (token.getRevogadoEm() == null) {
                token.setRevogadoEm(Instant.now());
                refreshTokens.save(token);
            }
        });
    }

    @Transactional
    public void revogarTodos(UUID usuarioId) {
        refreshTokens.deleteByUsuarioId(usuarioId);
    }

    private TokenResponse emitirPar(Usuario usuario) {
        String refresh = tokens.gerarRefreshToken();

        RefreshToken entidade = new RefreshToken();
        entidade.setUsuario(usuario);
        entidade.setTokenHash(tokens.hash(refresh));
        entidade.setExpiraEm(tokens.expiracaoRefreshToken());
        refreshTokens.save(entidade);

        String access = tokens.gerarAccessToken(usuario);
        return new TokenResponse(access, refresh, "Bearer", tokens.accessTtlSegundos(), resumo(usuario));
    }

    private UsuarioResumo resumo(Usuario usuario) {
        var loja = usuario.getLoja();
        return new UsuarioResumo(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPapel(),
                loja == null ? null : loja.getId(),
                loja == null ? null : loja.getNome());
    }
}
